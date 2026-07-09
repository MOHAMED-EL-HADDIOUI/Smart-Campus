# Contributing to SmartCampus

Thank you for your interest in contributing to SmartCampus! This guide will help you get started.

## Getting Started

1. Fork the repository
2. Clone your fork: `git clone https://github.com/your-username/smartcampus.git`
3. Create a feature branch: `git checkout -b feature/my-feature`
4. Make your changes
5. Run tests: `mvn test`
6. Commit with a descriptive message
7. Push and create a Pull Request

## Development Setup

### Prerequisites

- Java 21+
- Node.js 20+
- Docker 24+
- Docker Compose 2.x
- Git 2.40+

### Quick Start

```bash
# Start all services
docker compose up -d

# Verify
docker compose ps
```

## Code Standards

See [CODING_STANDARDS.md](CODING_STANDARDS.md) for detailed conventions.

### Commit Messages

Follow Conventional Commits:

```
feat: add department search endpoint
fix: resolve pagination offset issue
docs: update API reference
refactor: extract validation logic
test: add unit tests for module service
```

## Pull Request Process

1. Ensure all tests pass
2. Update documentation if needed
3. Add yourself to CONTRIBUTORS.md
4. Request review from at least one maintainer
5. Address review feedback

## Reporting Issues

- Use GitHub Issues
- Include steps to reproduce
- Include environment details
- Include error messages/logs

## Code Review

- All PRs require at least 1 approval
- Automated CI must pass
- No merge conflicts
- Documentation updated

## License

By contributing, you agree that your contributions will be licensed under the MIT License.
