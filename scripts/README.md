# SmartCampus Enterprise v2.0 - Deployment Scripts

This directory contains deployment scripts for SmartCampus Enterprise v2.0.

## Prerequisites

- Docker
- kubectl
- Helm (v3.0+)
- Terraform (optional)
- AWS CLI (for AWS deployment)

## Scripts

### deploy.sh

Main deployment script that handles various deployment strategies.

#### Usage

```bash
# Deploy to production with Kubernetes
./scripts/deploy.sh production kubernetes

# Deploy to production with Helm
./scripts/deploy.sh production helm

# Deploy to production with Terraform + Helm
./scripts/deploy.sh production terraform

# Deploy with Docker Compose
./scripts/deploy.sh production docker-compose

# Check deployment status
./scripts/deploy.sh status

# Rollback deployment
./scripts/deploy.sh rollback

# Cleanup resources
./scripts/deploy.sh cleanup
```

#### Deployment Strategies

1. **kubernetes**: Deploy using raw Kubernetes manifests
2. **helm**: Deploy using Helm chart
3. **terraform**: Deploy infrastructure with Terraform, then application with Helm
4. **docker-compose**: Deploy using Docker Compose for single-node setups

#### Environment Variables

The script loads environment variables from `.env.production`:

- Database credentials
- JWT secrets
- Redis passwords
- Domain configuration
- Monitoring settings

### Other Scripts

#### build.sh (optional)

Build Docker images:

```bash
#!/bin/bash
docker build -t smartcampus/backend:2.0 ./backend
docker build -t smartcampus/frontend:2.0 ./frontend
```

#### test.sh (optional)

Run deployment tests:

```bash
#!/bin/bash
helm test smartcampus -n smartcampus
```

## Configuration

### Environment File

Create `.env.production` from the example:

```bash
cp .env.production.example .env.production
# Edit .env.production with your values
```

### Docker Compose

For single-node deployment:

```bash
docker-compose -f docker-compose.prod.yml up -d
```

### Kubernetes

For cluster deployment:

```bash
kubectl apply -k k8s/base/
```

### Helm

For Helm deployment:

```bash
helm install smartcampus ./helm -n smartcampus --create-namespace
```

## Monitoring

### Prometheus

- URL: http://prometheus:9090
- Metrics: Backend, Frontend, PostgreSQL, Redis

### Grafana

- URL: http://grafana:3000
- Default credentials: admin/admin
- Dashboards: SmartCampus Overview

## Troubleshooting

### Check Logs

```bash
# Backend logs
kubectl logs -f deployment/smartcampus-backend -n smartcampus

# Frontend logs
kubectl logs -f deployment/smartcampus-frontend -n smartcampus

# Nginx logs
docker logs smartcampus-nginx
```

### Debug Pods

```bash
kubectl describe pod <pod-name> -n smartcampus
kubectl exec -it <pod-name> -n smartcampus -- /bin/sh
```

### Check Events

```bash
kubectl get events -n smartcampus --sort-by='.lastTimestamp'
```

## Cleanup

### Kubernetes

```bash
kubectl delete namespace smartcampus
```

### Docker Compose

```bash
docker-compose -f docker-compose.prod.yml down -v
```

### Terraform

```bash
cd terraform
terraform destroy
```

## Security Notes

- Never commit `.env.production` to version control
- Use sealed-secrets or external-secrets for Kubernetes secrets
- Rotate credentials regularly
- Enable TLS for all services
- Use network policies for service isolation
