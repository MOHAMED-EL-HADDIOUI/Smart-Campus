# SmartCampus Enterprise v2.0 - Kubernetes Manifests

This directory contains Kubernetes manifests for deploying SmartCampus Enterprise v2.0.

## Prerequisites

- Kubernetes cluster (v1.25+)
- kubectl configured
- Helm (v3.0+)
- Ingress controller (nginx-ingress)
- cert-manager (for TLS)

## Directory Structure

```
k8s/
├── namespace.yaml          # SmartCampus namespace
├── backend-deployment.yaml # Spring Boot deployment
├── backend-service.yaml    # Backend ClusterIP service
├── frontend-deployment.yaml # React app deployment
├── frontend-service.yaml   # Frontend ClusterIP service
├── postgres-statefulset.yaml # PostgreSQL statefulset
├── postgres-service.yaml   # PostgreSQL ClusterIP service
├── ingress.yaml            # Ingress with TLS
├── configmap.yaml          # Environment variables
├── secret.yaml             # Secrets (JWT, DB password)
├── hpa.yaml                # Horizontal Pod Autoscaler
└── README.md               # This file
```

## Deployment

### 1. Create Namespace

```bash
kubectl apply -f namespace.yaml
```

### 2. Apply Configuration

```bash
# Apply configmap and secrets
kubectl apply -f configmap.yaml
kubectl apply -f secret.yaml

# Apply database resources
kubectl apply -f postgres-statefulset.yaml
kubectl apply -f postgres-service.yaml

# Wait for PostgreSQL to be ready
kubectl wait --for=condition=ready pod -l app=smartcampus-postgres -n smartcampus --timeout=300s

# Apply application resources
kubectl apply -f backend-deployment.yaml
kubectl apply -f backend-service.yaml
kubectl apply -f frontend-deployment.yaml
kubectl apply -f frontend-service.yaml

# Apply HPA
kubectl apply -f hpa.yaml

# Apply ingress
kubectl apply -f ingress.yaml
```

### 3. Verify Deployment

```bash
# Check pod status
kubectl get pods -n smartcampus

# Check service status
kubectl get services -n smartcampus

# Check ingress status
kubectl get ingress -n smartcampus

# Check HPA status
kubectl get hpa -n smartcampus
```

## Configuration

### Environment Variables

The configuration is managed through ConfigMap and Secret resources:

- **ConfigMap** (`configmap.yaml`): Contains non-sensitive configuration
- **Secret** (`secret.yaml`): Contains sensitive data (passwords, JWT secrets)

### Resources

Resource limits are configured for each component:

- **Backend**: 500m-1000m CPU, 512Mi-1Gi memory
- **Frontend**: 200m-500m CPU, 256Mi-512Mi memory
- **PostgreSQL**: 500m-1000m CPU, 1Gi-2Gi memory

### Autoscaling

Horizontal Pod Autoscaler is configured for:

- **Backend**: 3-10 replicas, 70% CPU target
- **Frontend**: 3-10 replicas, 70% CPU target

## Monitoring

Health checks are configured for all services:

- **Backend**: `/actuator/health/liveness`, `/actuator/health/readiness`
- **Frontend**: `/health`
- **PostgreSQL**: `pg_isready`

## Security

- All containers run as non-root users
- Security contexts are configured
- TLS is enabled via Ingress
- Security headers are configured

## Troubleshooting

### Check Pod Logs

```bash
kubectl logs -f deployment/smartcampus-backend -n smartcampus
kubectl logs -f deployment/smartcampus-frontend -n smartcampus
```

### Debug Pod Issues

```bash
kubectl describe pod <pod-name> -n smartcampus
kubectl exec -it <pod-name> -n smartcampus -- /bin/sh
```

### Check Events

```bash
kubectl get events -n smartcampus --sort-by='.lastTimestamp'
```

## Cleanup

```bash
kubectl delete namespace smartcampus
```
