# SmartCampus Enterprise v2.0 - Helm Chart

This Helm chart deploys SmartCampus Enterprise v2.0 on a Kubernetes cluster.

## Prerequisites

- Kubernetes cluster (v1.25+)
- Helm (v3.0+)
- kubectl configured

## Installation

### 1. Add Repository (if using external chart)

```bash
helm repo add smartcampus https://charts.smartcampus.example.com
helm repo update
```

### 2. Install Chart

```bash
# Install with default values
helm install smartcampus ./helm -n smartcampus --create-namespace

# Install with custom values
helm install smartcampus ./helm -n smartcampus --create-namespace -f custom-values.yaml

# Install with set values
helm install smartcampus ./helm -n smartcampus --create-namespace \
  --set secrets.db.password=your_password \
  --set secrets.jwt.secret=your_jwt_secret
```

### 3. Upgrade Chart

```bash
helm upgrade smartcampus ./helm -n smartcampus
```

### 4. Uninstall Chart

```bash
helm uninstall smartcampus -n smartcampus
```

## Configuration

### Values File

The `values.yaml` file contains all configurable parameters. Key sections:

- **global**: Global settings (image registry, pull secrets)
- **backend**: Backend API configuration
- **frontend**: Frontend application configuration
- **postgres**: PostgreSQL database configuration
- **redis**: Redis cache configuration
- **ingress**: Ingress configuration
- **monitoring**: Prometheus and Grafana configuration
- **config**: Application configuration
- **secrets**: Sensitive configuration

### Custom Values

Create a `custom-values.yaml` file:

```yaml
# Example custom values
backend:
  replicaCount: 5
  resources:
    requests:
      cpu: "1000m"
      memory: "1Gi"
    limits:
      cpu: "2000m"
      memory: "2Gi"

frontend:
  replicaCount: 5

secrets:
  db:
    password: "your_secure_password"
  jwt:
    secret: "your_jwt_secret"

ingress:
  hosts:
    - host: smartcampus.example.com
      paths:
        - path: /
          pathType: Prefix
          service: frontend
          port: 80
```

### Install with Custom Values

```bash
helm install smartcampus ./helm -n smartcampus -f custom-values.yaml
```

## Templates

### Available Templates

- `deployment.yaml`: Backend and Frontend deployments
- `service.yaml`: Service definitions
- `ingress.yaml`: Ingress with TLS
- `configmap.yaml`: Configuration data
- `secret.yaml`: Sensitive data
- `hpa.yaml`: Horizontal Pod Autoscaler
- `namespace.yaml`: Namespace definition
- `postgres.yaml`: PostgreSQL StatefulSet
- `redis.yaml`: Redis Deployment
- `monitoring.yaml`: Prometheus and Grafana

### Template Functions

The chart includes helper functions in `_helpers.tpl`:

- `smartcampus.name`: Chart name
- `smartcampus.fullname`: Fully qualified name
- `smartcampus.chart`: Chart name and version
- `smartcampus.labels`: Common labels
- `smartcampus.selectorLabels`: Selector labels

## Testing

### Test Installation

```bash
helm test smartcampus -n smartcampus
```

### Dry Run

```bash
helm install smartcampus ./helm -n smartcampus --dry-run --debug
```

## Monitoring

When monitoring is enabled:

- **Prometheus**: http://smartcampus-prometheus:9090
- **Grafana**: http://smartcampus-grafana:3000

### Default Grafana Credentials

- Username: admin
- Password: (from values.yaml)

## Troubleshooting

### Check Release Status

```bash
helm status smartcampus -n smartcampus
```

### View Release History

```bash
helm history smartcampus -n smartcampus
```

### Rollback Release

```bash
helm rollback smartcampus <revision> -n smartcampus
```

### Debug Templates

```bash
helm template smartcampus ./helm -n smartcampus --debug
```

## Cleanup

```bash
helm uninstall smartcampus -n smartcampus
kubectl delete namespace smartcampus
```
