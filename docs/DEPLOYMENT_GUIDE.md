# SmartCampus Deployment Guide

Comprehensive deployment instructions for SmartCampus Enterprise v2.0.

**Version:** 2.0  
**Last Updated:** July 2026  
**Audience:** DevOps Engineers, System Administrators

---

## Table of Contents

1. [Docker Deployment](#1-docker-deployment)
2. [Kubernetes Deployment](#2-kubernetes-deployment)
3. [AWS Deployment](#3-aws-deployment)
4. [Azure Deployment](#4-azure-deployment)
5. [GCP Deployment](#5-gcp-deployment)
6. [Helm Deployment](#6-helm-deployment)
7. [Terraform Deployment](#7-terraform-deployment)

---

## 1. Docker Deployment

### 1.1 Development Setup

```bash
# Clone repository
git clone https://github.com/your-org/smartcampus.git
cd smartcampus

# Start all services
docker compose up -d

# Verify
docker compose ps
```

### 1.2 Production Setup

#### Create Production Compose File

Create `docker-compose.prod.yml`:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:16-alpine
    container_name: smartcampus-postgres
    restart: always
    environment:
      POSTGRES_DB: ${DB_NAME:-smartcampus}
      POSTGRES_USER: ${DB_USERNAME:-postgres}
      POSTGRES_PASSWORD: ${DB_PASSWORD}
      POSTGRES_INITDB_ARGS: "--auth-host=scram-sha-256"
    ports:
      - "127.0.0.1:5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./backups:/backups
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${DB_USERNAME:-postgres}"]
      interval: 10s
      timeout: 5s
      retries: 5
    deploy:
      resources:
        limits:
          memory: 1G
    logging:
      driver: "json-file"
      options:
        max-size: "10m"
        max-file: "3"

  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: smartcampus-backend
    restart: always
    ports:
      - "127.0.0.1:8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/${DB_NAME:-smartcampus}
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME:-postgres}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      JAVA_OPTS: "-Xms512m -Xmx1024m"
    depends_on:
      postgres:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/api/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
    deploy:
      resources:
        limits:
          memory: 1500M
    logging:
      driver: "json-file"
      options:
        max-size: "20m"
        max-file: "5"

  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile
    container_name: smartcampus-frontend
    restart: always
    ports:
      - "127.0.0.1:3000:80"
    depends_on:
      backend:
        condition: service_healthy
    deploy:
      resources:
        limits:
          memory: 256M
    logging:
      driver: "json-file"
      options:
        max-size: "5m"
        max-file: "3"

  nginx:
    image: nginx:alpine
    container_name: smartcampus-nginx
    restart: always
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf:ro
      - ./nginx/ssl:/etc/nginx/ssl:ro
    depends_on:
      - frontend
      - backend
    deploy:
      resources:
        limits:
          memory: 256M

networks:
  default:
    name: smartcampus-network

volumes:
  postgres_data:
```

#### Environment Configuration

Create `.env` file:

```bash
# Database
DB_NAME=smartcampus
DB_USERNAME=postgres
DB_PASSWORD=<strong-random-password>

# JWT - Generate with: openssl rand -base64 64
JWT_SECRET=<64-byte-random-base64-string>

# Mail (optional)
MAIL_USERNAME=smtp@yourdomain.com
MAIL_PASSWORD=<smtp-password>
```

#### Deploy

```bash
# Build and start
docker compose -f docker-compose.prod.yml up -d --build

# Check status
docker compose -f docker-compose.prod.yml ps

# View logs
docker compose -f docker-compose.prod.yml logs -f backend
```

### 1.3 SSL/TLS Configuration

#### Self-Signed Certificate (Development)

```bash
mkdir -p nginx/ssl

openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
  -keyout nginx/ssl/server.key \
  -out nginx/ssl/server.crt \
  -subj "/C=MA/ST=State/L=City/O=SmartCampus/CN=yourdomain.com"
```

#### Let's Encrypt (Production)

```bash
# Install certbot
sudo apt install certbot

# Obtain certificate
sudo certbot certonly --standalone -d yourdomain.com

# Copy certificates
sudo cp /etc/letsencrypt/live/yourdomain.com/fullchain.pem nginx/ssl/server.crt
sudo cp /etc/letsencrypt/live/yourdomain.com/privkey.pem nginx/ssl/server.key
```

---

## 2. Kubernetes Deployment

### 2.1 Prerequisites

- Kubernetes cluster (1.24+)
- kubectl configured
- Helm 3.x (optional)
- Container registry access

### 2.2 Namespace

```bash
kubectl create namespace smartcampus
```

### 2.3 Secrets

```bash
kubectl create secret generic smartcampus-secrets \
  --from-literal=DB_PASSWORD=<strong-password> \
  --from-literal=JWT_SECRET=<jwt-secret> \
  -n smartcampus
```

### 2.4 PostgreSQL Deployment

```yaml
# postgres-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: postgres
  namespace: smartcampus
spec:
  replicas: 1
  selector:
    matchLabels:
      app: postgres
  template:
    metadata:
      labels:
        app: postgres
    spec:
      containers:
      - name: postgres
        image: postgres:16-alpine
        ports:
        - containerPort: 5432
        env:
        - name: POSTGRES_DB
          value: smartcampus
        - name: POSTGRES_USER
          value: postgres
        - name: POSTGRES_PASSWORD
          valueFrom:
            secretKeyRef:
              name: smartcampus-secrets
              key: DB_PASSWORD
        volumeMounts:
        - name: postgres-data
          mountPath: /var/lib/postgresql/data
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
      volumes:
      - name: postgres-data
        persistentVolumeClaim:
          claimName: postgres-pvc
---
apiVersion: v1
kind: Service
metadata:
  name: postgres
  namespace: smartcampus
spec:
  selector:
    app: postgres
  ports:
  - port: 5432
    targetPort: 5432
---
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: postgres-pvc
  namespace: smartcampus
spec:
  accessModes:
    - ReadWriteOnce
  resources:
    requests:
      storage: 10Gi
```

### 2.5 Backend Deployment

```yaml
# backend-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: smartcampus-backend
  namespace: smartcampus
spec:
  replicas: 2
  selector:
    matchLabels:
      app: smartcampus-backend
  template:
    metadata:
      labels:
        app: smartcampus-backend
    spec:
      containers:
      - name: backend
        image: your-registry/smartcampus-backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_URL
          value: jdbc:postgresql://postgres:5432/smartcampus
        - name: SPRING_DATASOURCE_USERNAME
          value: postgres
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: smartcampus-secrets
              key: DB_PASSWORD
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: smartcampus-secrets
              key: JWT_SECRET
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /api/actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /api/actuator/health
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5
---
apiVersion: v1
kind: Service
metadata:
  name: smartcampus-backend
  namespace: smartcampus
spec:
  selector:
    app: smartcampus-backend
  ports:
  - port: 8080
    targetPort: 8080
```

### 2.6 Frontend Deployment

```yaml
# frontend-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: smartcampus-frontend
  namespace: smartcampus
spec:
  replicas: 2
  selector:
    matchLabels:
      app: smartcampus-frontend
  template:
    metadata:
      labels:
        app: smartcampus-frontend
    spec:
      containers:
      - name: frontend
        image: your-registry/smartcampus-frontend:latest
        ports:
        - containerPort: 80
        resources:
          requests:
            memory: "128Mi"
            cpu: "100m"
          limits:
            memory: "256Mi"
            cpu: "200m"
---
apiVersion: v1
kind: Service
metadata:
  name: smartcampus-frontend
  namespace: smartcampus
spec:
  selector:
    app: smartcampus-frontend
  ports:
  - port: 3000
    targetPort: 80
```

### 2.7 Ingress

```yaml
# ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: smartcampus-ingress
  namespace: smartcampus
  annotations:
    nginx.ingress.kubernetes.io/ssl-redirect: "true"
    nginx.ingress.kubernetes.io/force-ssl-redirect: "true"
    cert-manager.io/cluster-issuer: "letsencrypt-prod"
spec:
  tls:
  - hosts:
    - campus.yourdomain.com
    secretName: smartcampus-tls
  rules:
  - host: campus.yourdomain.com
    http:
      paths:
      - path: /api
        pathType: Prefix
        backend:
          service:
            name: smartcampus-backend
            port:
              number: 8080
      - path: /
        pathType: Prefix
        backend:
          service:
            name: smartcampus-frontend
            port:
              number: 3000
```

### 2.8 Deploy All Resources

```bash
kubectl apply -f postgres-deployment.yaml
kubectl apply -f backend-deployment.yaml
kubectl apply -f frontend-deployment.yaml
kubectl apply -f ingress.yaml

# Verify
kubectl get pods -n smartcampus
kubectl get svc -n smartcampus
kubectl get ingress -n smartcampus
```

---

## 3. AWS Deployment

### 3.1 Architecture

```
┌─────────────────────────────────────────────────────────┐
│                        AWS Cloud                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐    │
│  │   Route 53  │  │   ACM       │  │   CloudWatch│    │
│  │   (DNS)     │  │   (SSL)     │  │   (Monitor) │    │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘    │
│         │                │                │              │
│  ┌──────┴────────────────┴────────────────┴──────┐    │
│  │              Application Load Balancer         │    │
│  └──────────────────────┬────────────────────────┘    │
│                         │                              │
│  ┌──────────────────────┴────────────────────────┐    │
│  │              ECS Fargate Cluster               │    │
│  │  ┌─────────────┐  ┌─────────────┐             │    │
│  │  │   Backend   │  │   Frontend  │             │    │
│  │  │   Tasks     │  │   Tasks     │             │    │
│  │  └─────────────┘  └─────────────┘             │    │
│  └──────────────────────┬────────────────────────┘    │
│                         │                              │
│  ┌──────────────────────┴────────────────────────┐    │
│  │              Amazon RDS (PostgreSQL)           │    │
│  │              + ElastiCache (Redis)             │    │
│  └───────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

### 3.2 ECS Deployment

#### Task Definition (Backend)

```json
{
  "family": "smartcampus-backend",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["FARGATE"],
  "cpu": "512",
  "memory": "1024",
  "containerDefinitions": [
    {
      "name": "backend",
      "image": "your-account.dkr.ecr.region.amazonaws.com/smartcampus-backend:latest",
      "portMappings": [
        {
          "containerPort": 8080,
          "protocol": "tcp"
        }
      ],
      "environment": [
        {
          "name": "SPRING_DATASOURCE_URL",
          "value": "jdbc:postgresql://your-rds-endpoint:5432/smartcampus"
        }
      ],
      "secrets": [
        {
          "name": "SPRING_DATASOURCE_PASSWORD",
          "valueFrom": "arn:aws:ssm:region:account:parameter/smartcampus/db-password"
        },
        {
          "name": "JWT_SECRET",
          "valueFrom": "arn:aws:ssm:region:account:parameter/smartcampus/jwt-secret"
        }
      ],
      "logConfiguration": {
        "logDriver": "awslogs",
        "options": {
          "awslogs-group": "/ecs/smartcampus-backend",
          "awslogs-region": "us-east-1",
          "awslogs-stream-prefix": "ecs"
        }
      },
      "healthCheck": {
        "command": ["CMD-SHELL", "curl -f http://localhost:8080/api/actuator/health || exit 1"],
        "interval": 30,
        "timeout": 5,
        "retries": 3
      }
    }
  ]
}
```

### 3.3 RDS Setup

```bash
# Create RDS instance
aws rds create-db-instance \
  --db-instance-identifier smartcampus-db \
  --db-instance-class db.t3.medium \
  --engine postgres \
  --engine-version 16 \
  --master-username postgres \
  --master-user-password <password> \
  --allocated-storage 20 \
  --storage-type gp3 \
  --vpc-security-group-ids sg-xxx \
  --db-subnet-group-name smartcampus-subnet \
  --backup-retention-period 7 \
  --multi-az
```

### 3.4 ECR Push

```bash
# Login to ECR
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin your-account.dkr.ecr.us-east-1.amazonaws.com

# Build and push
docker build -t smartcampus-backend ./backend
docker tag smartcampus-backend:latest your-account.dkr.ecr.us-east-1.amazonaws.com/smartcampus-backend:latest
docker push your-account.dkr.ecr.us-east-1.amazonaws.com/smartcampus-backend:latest
```

---

## 4. Azure Deployment

### 4.1 Architecture

```
┌─────────────────────────────────────────────────────────┐
│                      Azure Cloud                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐    │
│  │  Azure DNS  │  │  Key Vault  │  │ App Insights │    │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘    │
│         │                │                │              │
│  ┌──────┴────────────────┴────────────────┴──────┐    │
│  │         Azure Application Gateway             │    │
│  └──────────────────────┬────────────────────────┘    │
│                         │                              │
│  ┌──────────────────────┴────────────────────────┐    │
│  │              Azure Container Instances        │    │
│  │  ┌─────────────┐  ┌─────────────┐             │    │
│  │  │   Backend   │  │   Frontend  │             │    │
│  │  │   Container │  │   Container │             │    │
│  │  └─────────────┘  └─────────────┘             │    │
│  └──────────────────────┬────────────────────────┘    │
│                         │                              │
│  ┌──────────────────────┴────────────────────────┐    │
│  │              Azure Database for PostgreSQL     │    │
│  │              + Azure Cache for Redis           │    │
│  └───────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

### 4.2 Azure Container Instances

```bash
# Create resource group
az group create --name smartcampus-rg --location eastus

# Create container group
az container create \
  --resource-group smartcampus-rg \
  --name smartcampus-backend \
  --image your-registry/smartcampus-backend:latest \
  --dns-name-label smartcampus-api \
  --ports 8080 \
  --environment-variables \
    SPRING_DATASOURCE_URL="jdbc:postgresql://your-pg-server.postgres.database.azure.com:5432/smartcampus" \
    SPRING_DATASOURCE_USERNAME="postgres@your-pg-server" \
  --secure-environment-variables \
    SPRING_DATASOURCE_PASSWORD="<password>" \
    JWT_SECRET="<jwt-secret>" \
  --cpu 2 \
  --memory 4
```

### 4.3 Azure Database for PostgreSQL

```bash
# Create PostgreSQL server
az postgres server create \
  --resource-group smartcampus-rg \
  --name smartcampus-pg \
  --location eastus \
  --sku-name Standard_D2s_v3 \
  --storage-size 20480 \
  --admin-user postgres \
  --admin-password <password> \
  --version 16

# Create database
az postgres db create \
  --resource-group smartcampus-rg \
  --server-name smartcampus-pg \
  --name smartcampus
```

### 4.4 Azure Key Vault

```bash
# Create Key Vault
az keyvault create \
  --resource-group smartcampus-rg \
  --name smartcampus-vault \
  --location eastus

# Store secrets
az keyvault secret set --vault-name smartcampus-vault --name "db-password" --value "<password>"
az keyvault secret set --vault-name smartcampus-vault --name "jwt-secret" --value "<jwt-secret>"
```

---

## 5. GCP Deployment

### 5.1 Architecture

```
┌─────────────────────────────────────────────────────────┐
│                      GCP Cloud                           │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐    │
│  │ Cloud DNS   │  │  Secret Mgr │  │ Cloud Monit │    │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘    │
│         │                │                │              │
│  ┌──────┴────────────────┴────────────────┴──────┐    │
│  │         Cloud Load Balancer                    │    │
│  └──────────────────────┬────────────────────────┘    │
│                         │                              │
│  ┌──────────────────────┴────────────────────────┐    │
│  │         Google Kubernetes Engine (GKE)         │    │
│  │  ┌─────────────┐  ┌─────────────┐             │    │
│  │  │   Backend   │  │   Frontend  │             │    │
│  │  │   Pods      │  │   Pods      │             │    │
│  │  └─────────────┘  └─────────────┘             │    │
│  └──────────────────────┬────────────────────────┘    │
│                         │                              │
│  ┌──────────────────────┴────────────────────────┐    │
│  │         Cloud SQL (PostgreSQL)                 │    │
│  │         + Memorystore (Redis)                  │    │
│  └───────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

### 5.2 GKE Deployment

```bash
# Create GKE cluster
gcloud container clusters create smartcampus-cluster \
  --num-nodes=3 \
  --machine-type=e2-standard-2 \
  --zone=us-central1-a

# Get credentials
gcloud container clusters get-credentials smartcampus-cluster --zone us-central1-a
```

### 5.3 Cloud SQL

```bash
# Create Cloud SQL instance
gcloud sql instances create smartcampus-pg \
  --database-version=POSTGRES_16 \
  --tier=db-custom-2-4096 \
  --region=us-central1

# Create database
gcloud sql databases create smartcampus --instance=smartcampus-pg
```

### 5.4 Deploy to GKE

```bash
# Apply Kubernetes manifests
kubectl apply -f k8s/

# Verify
kubectl get pods
kubectl get services
```

---

## 6. Helm Deployment

### 6.1 Helm Chart Structure

```
helm/
└── smartcampus/
    ├── Chart.yaml
    ├── values.yaml
    ├── templates/
    │   ├── _helpers.tpl
    │   ├── deployment-backend.yaml
    │   ├── deployment-frontend.yaml
    │   ├── deployment-postgres.yaml
    │   ├── service-backend.yaml
    │   ├── service-frontend.yaml
    │   ├── service-postgres.yaml
    │   ├── ingress.yaml
    │   ├── configmap.yaml
    │   ├── secret.yaml
    │   └── hpa.yaml
    └── tests/
        └── test-connection.yaml
```

### 6.2 Values Configuration

```yaml
# values.yaml
global:
  imageRegistry: your-registry
  imagePullSecrets:
    - name: registry-secret

backend:
  replicaCount: 2
  image:
    repository: smartcampus-backend
    tag: latest
    pullPolicy: IfNotPresent
  service:
    type: ClusterIP
    port: 8080
  resources:
    requests:
      memory: 512Mi
      cpu: 250m
    limits:
      memory: 1Gi
      cpu: 500m
  autoscaling:
    enabled: true
    minReplicas: 2
    maxReplicas: 10
    targetCPUUtilizationPercentage: 70

frontend:
  replicaCount: 2
  image:
    repository: smartcampus-frontend
    tag: latest
    pullPolicy: IfNotPresent
  service:
    type: ClusterIP
    port: 3000
  resources:
    requests:
      memory: 128Mi
      cpu: 100m
    limits:
      memory: 256Mi
      cpu: 200m

postgres:
  enabled: true
  image:
    repository: postgres
    tag: "16-alpine"
  persistence:
    enabled: true
    size: 10Gi
  resources:
    requests:
      memory: 512Mi
      cpu: 250m
    limits:
      memory: 1Gi
      cpu: 500m

redis:
  enabled: true
  image:
    repository: redis
    tag: "7-alpine"
  persistence:
    enabled: true
    size: 1Gi

ingress:
  enabled: true
  className: nginx
  annotations:
    cert-manager.io/cluster-issuer: letsencrypt-prod
  hosts:
    - host: campus.yourdomain.com
      paths:
        - path: /api
          pathType: Prefix
          backend:
            service:
              name: smartcampus-backend
              port:
                number: 8080
        - path: /
          pathType: Prefix
          backend:
            service:
              name: smartcampus-frontend
              port:
                number: 3000
  tls:
    - secretName: smartcampus-tls
      hosts:
        - campus.yourdomain.com
```

### 6.3 Install Chart

```bash
# Add repository (if using remote chart)
helm repo add smartcampus https://your-registry.com/charts
helm repo update

# Install chart
helm install smartcampus ./helm/smartcampus \
  --namespace smartcampus \
  --create-namespace \
  --values values.yaml

# Upgrade
helm upgrade smartcampus ./helm/smartcampus \
  --namespace smartcampus \
  --values values.yaml

# Uninstall
helm uninstall smartcampus --namespace smartcampus
```

---

## 7. Terraform Deployment

### 7.1 Terraform Structure

```
terraform/
├── main.tf
├── variables.tf
├── outputs.tf
├── modules/
│   ├── vpc/
│   ├── ecs/
│   ├── rds/
│   └── alb/
└── environments/
    ├── dev/
    ├── staging/
    └── prod/
```

### 7.2 Main Configuration

```hcl
# main.tf
provider "aws" {
  region = var.aws_region
}

module "vpc" {
  source = "./modules/vpc"

  environment = var.environment
  vpc_cidr    = var.vpc_cidr
}

module "rds" {
  source = "./modules/rds"

  environment         = var.environment
  vpc_id             = module.vpc.vpc_id
  subnet_ids         = module.vpc.private_subnet_ids
  instance_class     = var.db_instance_class
  allocated_storage  = var.db_allocated_storage
  master_username    = var.db_master_username
  master_password    = var.db_master_password
}

module "ecs" {
  source = "./modules/ecs"

  environment        = var.environment
  vpc_id            = module.vpc.vpc_id
  subnet_ids        = module.vpc.private_subnet_ids
  db_endpoint       = module.rds.endpoint
  db_password       = var.db_master_password
  jwt_secret        = var.jwt_secret
  backend_image     = var.backend_image
  frontend_image    = var.frontend_image
}

module "alb" {
  source = "./modules/alb"

  environment      = var.environment
  vpc_id          = module.vpc.vpc_id
  subnet_ids      = module.vpc.public_subnet_ids
  backend_service = module.ecs.backend_service
  frontend_service = module.ecs.frontend_service
}
```

### 7.3 Variables

```hcl
# variables.tf
variable "aws_region" {
  description = "AWS region"
  type        = string
  default     = "us-east-1"
}

variable "environment" {
  description = "Environment name"
  type        = string
  default     = "prod"
}

variable "vpc_cidr" {
  description = "VPC CIDR block"
  type        = string
  default     = "10.0.0.0/16"
}

variable "db_instance_class" {
  description = "RDS instance class"
  type        = string
  default     = "db.t3.medium"
}

variable "db_allocated_storage" {
  description = "RDS allocated storage in GB"
  type        = number
  default     = 20
}

variable "db_master_username" {
  description = "Database master username"
  type        = string
}

variable "db_master_password" {
  description = "Database master password"
  type        = string
  sensitive   = true
}

variable "jwt_secret" {
  description = "JWT secret key"
  type        = string
  sensitive   = true
}

variable "backend_image" {
  description = "Backend Docker image"
  type        = string
}

variable "frontend_image" {
  description = "Frontend Docker image"
  type        = string
}
```

### 7.4 Deploy

```bash
# Initialize
cd terraform/environments/prod
terraform init

# Plan
terraform plan -var-file="terraform.tfvars"

# Apply
terraform apply -var-file="terraform.tfvars"

# Destroy (when needed)
terraform destroy -var-file="terraform.tfvars"
```

### 7.5 Environment Files

```hcl
# environments/prod/terraform.tfvars
aws_region         = "us-east-1"
environment        = "prod"
vpc_cidr           = "10.0.0.0/16"
db_instance_class  = "db.t3.medium"
db_allocated_storage = 20
db_master_username = "postgres"
db_master_password = "strong-password"
jwt_secret         = "jwt-secret"
backend_image      = "your-account.dkr.ecr.us-east-1.amazonaws.com/smartcampus-backend:latest"
frontend_image     = "your-account.dkr.ecr.us-east-1.amazonaws.com/smartcampus-frontend:latest"
```

---

## Appendix A: Deployment Checklist

### Pre-Deployment

- [ ] Database credentials configured
- [ ] JWT secret generated
- [ ] SSL certificates obtained
- [ ] DNS records configured
- [ ] Container images built and pushed
- [ ] Environment variables set
- [ ] Backup strategy configured
- [ ] Monitoring enabled

### Post-Deployment

- [ ] Health checks passing
- [ ] API endpoints accessible
- [ ] Frontend loading correctly
- [ ] Database connectivity verified
- [ ] SSL certificates valid
- [ ] Logs flowing to monitoring
- [ ] Backups running on schedule
- [ ] Performance baseline established

---

## Appendix B: Rollback Procedures

### Docker Rollback

```bash
# Rollback to previous version
docker compose -f docker-compose.prod.yml down
docker compose -f docker-compose.prod.yml up -d --no-deps backend=previous-tag
```

### Kubernetes Rollback

```bash
# Rollback deployment
kubectl rollout undo deployment/smartcampus-backend -n smartcampus

# Check rollout history
kubectl rollout history deployment/smartcampus-backend -n smartcampus
```

### Helm Rollback

```bash
# Rollback to previous release
helm rollback smartcampus 1 --namespace smartcampus

# Rollback to specific revision
helm rollback smartcampus 3 --namespace smartcampus
```

### Terraform Rollback

```bash
# Revert to previous state
terraform apply -var-file="terraform.tfvars" -target=module.ecs
```

---

*SmartCampus Deployment Guide v2.0 — Internal Use Only*
