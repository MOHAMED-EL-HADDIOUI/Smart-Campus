# API Playground

An interactive API explorer for testing SmartCampus endpoints directly in the browser.

## Features

- **Try-It-Out** - Execute API calls and see responses in real time
- **Authentication** - Login and manage tokens within the playground
- **Request Builder** - Construct requests with headers, body, and query params
- **Response Viewer** - Formatted JSON response with status codes and timing
- **History** - Track and replay previous requests
- **Code Generation** - Generate code snippets in Java, TypeScript, Python, Go, and cURL

## Usage

1. Open `index.html` in a browser
2. Enter your API base URL (default: `http://localhost:8080/api`)
3. Authenticate using the login form
4. Select an endpoint from the sidebar
5. Configure parameters and execute

## Standalone

The playground is a single HTML file with no build step required. Open `index.html` directly or serve with any static file server:

```bash
# Using Python
cd developer-portal/playground
python -m http.server 8090

# Using Node.js
npx serve developer-portal/playground
```
