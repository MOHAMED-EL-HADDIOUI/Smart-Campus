#!/bin/bash

# SmartCampus Enterprise v2.0 - Deployment Script
# This script handles deployment to various environments

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
PROJECT_NAME="smartcampus"
ENVIRONMENT="${1:-production}"
DEPLOYMENT_STRATEGY="${2:-rolling}"
NAMESPACE="smartcampus"

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to check prerequisites
check_prerequisites() {
    print_status "Checking prerequisites..."
    
    local missing=0
    
    if ! command_exists docker; then
        print_error "Docker is not installed"
        missing=1
    fi
    
    if ! command_exists kubectl; then
        print_error "kubectl is not installed"
        missing=1
    fi
    
    if ! command_exists helm; then
        print_error "Helm is not installed"
        missing=1
    fi
    
    if ! command_exists terraform; then
        print_warning "Terraform is not installed (optional for Kubernetes deployment)"
    fi
    
    if [ $missing -eq 1 ]; then
        print_error "Missing prerequisites. Please install the required tools."
        exit 1
    fi
    
    print_success "All prerequisites are satisfied"
}

# Function to load environment variables
load_env() {
    print_status "Loading environment variables..."
    
    if [ -f ".env.production" ]; then
        export $(grep -v '^#' .env.production | xargs)
        print_success "Loaded .env.production"
    else
        print_warning ".env.production not found. Using default values."
    fi
}

# Function to build Docker images
build_images() {
    print_status "Building Docker images..."
    
    local tag="${DOCKER_TAG:-2.0}"
    local registry="${DOCKER_REGISTRY:-smartcampus}"
    
    # Build backend image
    print_status "Building backend image..."
    docker build -t "${registry}/backend:${tag}" ./backend
    print_success "Backend image built successfully"
    
    # Build frontend image
    print_status "Building frontend image..."
    docker build -t "${registry}/frontend:${tag}" ./frontend
    print_success "Frontend image built successfully"
    
    # Tag images for registry
    print_status "Tagging images..."
    docker tag "${registry}/backend:${tag}" "${registry}/backend:latest"
    docker tag "${registry}/frontend:${tag}" "${registry}/frontend:latest"
    print_success "Images tagged successfully"
}

# Function to push images to registry
push_images() {
    print_status "Pushing images to registry..."
    
    local tag="${DOCKER_TAG:-2.0}"
    local registry="${DOCKER_REGISTRY:-smartcampus}"
    
    # Check if logged in to Docker registry
    if ! docker info > /dev/null 2>&1; then
        print_error "Not logged in to Docker registry. Please login first."
        exit 1
    fi
    
    # Push images
    docker push "${registry}/backend:${tag}"
    docker push "${registry}/backend:latest"
    docker push "${registry}/frontend:${tag}"
    docker push "${registry}/frontend:latest"
    
    print_success "Images pushed successfully"
}

# Function to deploy using Kubernetes manifests
deploy_k8s() {
    print_status "Deploying to Kubernetes cluster..."
    
    # Apply namespace
    kubectl apply -f k8s/base/namespace.yaml
    
    # Apply configmap and secrets
    kubectl apply -f k8s/base/configmap.yaml
    kubectl apply -f k8s/base/secret.yaml
    
    # Apply database resources
    kubectl apply -f k8s/base/postgres-statefulset.yaml
    kubectl apply -f k8s/base/postgres-service.yaml
    
    # Wait for PostgreSQL to be ready
    print_status "Waiting for PostgreSQL to be ready..."
    kubectl wait --for=condition=ready pod -l app=smartcampus-postgres -n ${NAMESPACE} --timeout=300s
    
    # Apply application resources
    kubectl apply -f k8s/base/backend-deployment.yaml
    kubectl apply -f k8s/base/backend-service.yaml
    kubectl apply -f k8s/base/frontend-deployment.yaml
    kubectl apply -f k8s/base/frontend-service.yaml
    
    # Apply HPA
    kubectl apply -f k8s/base/hpa.yaml
    
    # Apply ingress
    kubectl apply -f k8s/base/ingress.yaml
    
    print_success "Kubernetes deployment completed successfully"
}

# Function to deploy using Helm
deploy_helm() {
    print_status "Deploying with Helm..."
    
    # Create namespace if it doesn't exist
    kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -
    
    # Deploy with Helm
    helm upgrade --install ${PROJECT_NAME} ./helm \
        --namespace ${NAMESPACE} \
        --values ./helm/values.yaml \
        --set secrets.db.password="${DB_PASSWORD}" \
        --set secrets.jwt.secret="${JWT_SECRET}" \
        --set secrets.redis.password="${REDIS_PASSWORD}" \
        --set ingress.hosts[0].host="${DOMAIN_NAME}" \
        --set ingress.tls[0].hosts[0]="${DOMAIN_NAME}" \
        --set ingress.tls[0].secretName="smartcampus-tls" \
        --wait \
        --timeout 300s
    
    print_success "Helm deployment completed successfully"
}

# Function to deploy infrastructure with Terraform
deploy_terraform() {
    print_status "Deploying infrastructure with Terraform..."
    
    cd terraform
    
    # Initialize Terraform
    terraform init
    
    # Plan deployment
    terraform plan -var="environment=${ENVIRONMENT}" -var="db_password=${DB_PASSWORD}" -var="db_username=${DB_USERNAME}"
    
    # Ask for confirmation
    read -p "Do you want to apply the Terraform changes? (y/N) " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        # Apply deployment
        terraform apply -var="environment=${ENVIRONMENT}" -var="db_password=${DB_PASSWORD}" -var="db_username=${DB_USERNAME}" -auto-approve
        
        # Get outputs
        terraform output -json > ../terraform-outputs.json
        print_success "Terraform deployment completed successfully"
    else
        print_warning "Terraform deployment cancelled"
        cd ..
        exit 1
    fi
    
    cd ..
}

# Function to deploy with Docker Compose
deploy_docker_compose() {
    print_status "Deploying with Docker Compose..."
    
    # Stop existing containers
    docker-compose -f docker-compose.prod.yml down
    
    # Start services
    docker-compose -f docker-compose.prod.yml up -d
    
    # Wait for services to be healthy
    print_status "Waiting for services to be healthy..."
    sleep 30
    
    # Check service status
    docker-compose -f docker-compose.prod.yml ps
    
    print_success "Docker Compose deployment completed successfully"
}

# Function to verify deployment
verify_deployment() {
    print_status "Verifying deployment..."
    
    local max_attempts=30
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        print_status "Attempt $attempt of $max_attempts..."
        
        # Check if all pods are running
        if kubectl get pods -n ${NAMESPACE} -l app=smartcampus-backend -o jsonpath='{.items[*].status.phase}' | grep -q "Running"; then
            print_success "Backend pods are running"
            break
        fi
        
        if [ $attempt -eq $max_attempts ]; then
            print_error "Deployment verification failed"
            exit 1
        fi
        
        sleep 10
        attempt=$((attempt + 1))
    done
    
    # Check if services are accessible
    print_status "Checking service endpoints..."
    
    # Get service URLs
    BACKEND_URL=$(kubectl get service smartcampus-backend -n ${NAMESPACE} -o jsonpath='{.status.loadBalancer.ingress[0].hostname}')
    FRONTEND_URL=$(kubectl get service smartcampus-frontend -n ${NAMESPACE} -o jsonpath='{.status.loadBalancer.ingress[0].hostname}')
    
    if [ -n "$BACKEND_URL" ]; then
        print_success "Backend service is accessible at: http://${BACKEND_URL}"
    fi
    
    if [ -n "$FRONTEND_URL" ]; then
        print_success "Frontend service is accessible at: http://${FRONTEND_URL}"
    fi
    
    print_success "Deployment verification completed successfully"
}

# Function to show deployment status
show_status() {
    print_status "Deployment Status:"
    
    echo ""
    echo "=== Kubernetes Resources ==="
    kubectl get all -n ${NAMESPACE}
    
    echo ""
    echo "=== Pod Status ==="
    kubectl get pods -n ${NAMESPACE} -o wide
    
    echo ""
    echo "=== Service Status ==="
    kubectl get services -n ${NAMESPACE}
    
    echo ""
    echo "=== Ingress Status ==="
    kubectl get ingress -n ${NAMESPACE}
    
    echo ""
    echo "=== HPA Status ==="
    kubectl get hpa -n ${NAMESPACE}
}

# Function to rollback deployment
rollback_deployment() {
    print_warning "Rolling back deployment..."
    
    # Rollback backend deployment
    kubectl rollout undo deployment/smartcampus-backend -n ${NAMESPACE}
    
    # Rollback frontend deployment
    kubectl rollout undo deployment/smartcampus-frontend -n ${NAMESPACE}
    
    print_success "Rollback completed successfully"
}

# Function to clean up resources
cleanup() {
    print_status "Cleaning up resources..."
    
    # Remove temporary files
    rm -f terraform-outputs.json
    
    # Clean up Docker images
    docker image prune -f
    
    print_success "Cleanup completed successfully"
}

# Main function
main() {
    echo "=========================================="
    echo "SmartCampus Enterprise v2.0 Deployment"
    echo "=========================================="
    echo ""
    
    # Check prerequisites
    check_prerequisites
    
    # Load environment variables
    load_env
    
    # Build and push images
    build_images
    push_images
    
    # Deploy based on strategy
    case "$DEPLOYMENT_STRATEGY" in
        "kubernetes")
            deploy_k8s
            ;;
        "helm")
            deploy_helm
            ;;
        "terraform")
            deploy_terraform
            deploy_helm
            ;;
        "docker-compose")
            deploy_docker_compose
            ;;
        *)
            print_error "Unknown deployment strategy: $DEPLOYMENT_STRATEGY"
            echo "Usage: $0 [environment] [strategy]"
            echo "  strategy: kubernetes, helm, terraform, docker-compose"
            exit 1
            ;;
    esac
    
    # Verify deployment
    verify_deployment
    
    # Show deployment status
    show_status
    
    # Clean up
    cleanup
    
    print_success "Deployment completed successfully!"
    echo ""
    echo "Next steps:"
    echo "1. Verify all services are running"
    echo "2. Check application logs"
    echo "3. Test application functionality"
    echo "4. Monitor application performance"
}

# Handle script arguments
case "$1" in
    "status")
        check_prerequisites
        load_env
        show_status
        ;;
    "rollback")
        check_prerequisites
        load_env
        rollback_deployment
        ;;
    "cleanup")
        cleanup
        ;;
    *)
        main
        ;;
esac
