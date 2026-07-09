# Python SDK Guide

The SmartCampus Python SDK provides a synchronous and asynchronous client for integrating with the SmartCampus API.

## Installation

```bash
pip install smartcampus
```

## Quick Start

```python
from smartcampus import SmartCampusClient

client = SmartCampusClient(
    base_url="http://localhost:8080/api",
    client_id="your-client-id",
    client_secret="your-client-secret"
)

# List departments
departments = client.departments.list(page=0, size=10)
for dept in departments.content:
    print(dept.name)

# Create a department
new_dept = client.departments.create(
    name="Data Science",
    code="DS",
    description="Department of Data Science"
)
print(f"Created: {new_dept.id}")
```

## Configuration

```python
client = SmartCampusClient(
    base_url="http://localhost:8080/api",
    client_id="your-client-id",
    client_secret="your-client-secret",
    timeout=30,
    max_retries=3,
    retry_delay=1.0
)
```

## API Modules

```python
# Departments
departments = client.departments.list(page=0, size=10)
dept = client.departments.get(1)
client.departments.create(name="CS", code="CS")
client.departments.update(1, name="Computer Science")
client.departments.delete(1)

# Programs
programs = client.programs.list(department_id=1)
program = client.programs.get(1)

# Modules
modules = client.modules.list(page=0, size=10)

# Teachers
teachers = client.teachers.list(type="PERMANENT")

# Dashboard
stats = client.dashboard.get_stats()

# Export
pdf = client.export.departments(format="pdf")
excel = client.export.modules(format="xlsx")
```

## Error Handling

```python
from smartcampus.exceptions import (
    SmartCampusError,
    NotFoundError,
    ValidationError,
    UnauthorizedError,
    RateLimitError
)

try:
    dept = client.departments.get(999)
except NotFoundError:
    print("Not found")
except ValidationError as e:
    for detail in e.details:
        print(f"{detail['field']}: {detail['message']}")
except RateLimitError as e:
    print(f"Rate limited, retry after: {e.retry_after}s")
except SmartCampusError as e:
    print(f"API error: {e.status} - {e.message}")
```

## Async Support

```python
import asyncio
from smartcampus import AsyncSmartCampusClient

async def main():
    client = AsyncSmartCampusClient(
        base_url="http://localhost:8080/api",
        client_id="your-client-id",
        client_secret="your-client-secret"
    )

    departments = await client.departments.list(page=0, size=10)
    for dept in departments.content:
        print(dept.name)

    await client.close()

asyncio.run(main())
```

## Webhooks

```python
from smartcampus.webhooks import WebhookVerifier
from flask import Flask, request, jsonify

app = Flask(__name__)
verifier = WebhookVerifier("your-webhook-secret")

@app.route("/webhooks/smartcampus", methods=["POST"])
def webhook():
    signature = request.headers.get("X-SmartCampus-Signature", "")
    if not verifier.verify(request.data, signature):
        return jsonify({"error": "Invalid signature"}), 401

    event = request.json
    print(f"Received: {event['event']}")
    return jsonify({"received": True}), 200
```

## Pagination

```python
# Iterate all results
for dept in client.departments.list_all():
    print(dept.name)

# Manual pagination
page = client.departments.list(page=0, size=10)
while page.number < page.total_pages - 1:
    page = client.departments.list(page=page.number + 1, size=10)
```

## Context Manager

```python
with SmartCampusClient(
    base_url="http://localhost:8080/api",
    client_id="your-client-id",
    client_secret="your-client-secret"
) as client:
    departments = client.departments.list(page=0, size=10)
    # Client is automatically closed when exiting the context
```
