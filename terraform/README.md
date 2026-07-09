# SmartCampus Enterprise v2.0 - Terraform Configuration

This Terraform configuration provisions AWS infrastructure for SmartCampus Enterprise v2.0.

## Prerequisites

- AWS CLI configured
- Terraform (v1.0+)
- kubectl configured
- Helm (v3.0+)

## Infrastructure Components

- **VPC**: Virtual Private Cloud with public/private subnets
- **EKS**: Managed Kubernetes cluster
- **RDS**: Managed PostgreSQL database
- **ElastiCache**: Managed Redis cache
- **S3**: Static asset storage
- **CloudFront**: CDN for static assets
- **Route53**: DNS management

## Directory Structure

```
terraform/
├── main.tf          # Main configuration
├── variables.tf     # Input variables
├── outputs.tf       # Output values
├── providers.tf     # Provider configuration
└── README.md        # This file
```

## Deployment

### 1. Initialize Terraform

```bash
cd terraform
terraform init
```

### 2. Plan Deployment

```bash
terraform plan \
  -var="environment=production" \
  -var="db_password=your_password" \
  -var="db_username=admin"
```

### 3. Apply Deployment

```bash
terraform apply \
  -var="environment=production" \
  -var="db_password=your_password" \
  -var="db_username=admin"
```

### 4. Configure kubectl

```bash
aws eks update-kubeconfig \
  --region us-west-2 \
  --name smartcampus-production
```

### 5. Deploy Application

```bash
# Using Helm
helm install smartcampus ../helm -n smartcampus --create-namespace

# Or using kubectl
kubectl apply -f ../k8s/
```

## Configuration

### Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `aws_region` | AWS region | `us-west-2` |
| `project_name` | Project name | `smartcampus` |
| `environment` | Environment | `production` |
| `cluster_version` | Kubernetes version | `1.28` |
| `vpc_cidr` | VPC CIDR block | `10.0.0.0/16` |
| `db_instance_class` | RDS instance class | `db.t3.medium` |
| `db_allocated_storage` | RDS storage (GB) | `20` |
| `db_name` | Database name | `smartcampus` |
| `db_username` | Database username | - |
| `db_password` | Database password | - |
| `redis_node_type` | Redis node type | `cache.t3.medium` |
| `domain_name` | Domain name | `smartcampus.example.com` |
| `acm_certificate_arn` | ACM certificate ARN | - |
| `route53_zone_id` | Route53 zone ID | - |

### Outputs

| Output | Description |
|--------|-------------|
| `cluster_name` | EKS cluster name |
| `cluster_endpoint` | EKS cluster endpoint |
| `vpc_id` | VPC ID |
| `private_subnets` | Private subnet IDs |
| `public_subnets` | Public subnet IDs |
| `rds_endpoint` | RDS endpoint |
| `redis_endpoint` | Redis endpoint |
| `static_bucket_name` | S3 bucket name |
| `cloudfront_distribution_id` | CloudFront distribution ID |
| `kubeconfig_command` | Command to update kubeconfig |

## Cost Estimation

Estimated monthly costs for production environment:

- **EKS**: ~$73 (control plane)
- **EC2 (t3.medium x3)**: ~$100
- **RDS (db.t3.medium)**: ~$50
- **ElastiCache (cache.t3.medium)**: ~$50
- **S3**: ~$5
- **CloudFront**: ~$10
- **Data Transfer**: ~$20

**Total**: ~$308/month (varies by usage)

## Security

- VPC with private subnets for databases
- Security groups for network isolation
- Encryption at rest for RDS and ElastiCache
- HTTPS via ACM certificates
- IAM roles for service accounts

## Monitoring

- CloudWatch logs for EKS
- RDS performance insights
- ElastiCache metrics
- CloudFront access logs

## Cleanup

```bash
terraform destroy \
  -var="environment=production" \
  -var="db_password=your_password" \
  -var="db_username=admin"
```

**Warning**: This will delete all AWS resources created by this configuration.
