# Tutorial 5: Building Plugins

This tutorial covers building plugins to extend the SmartCampus platform.

## What You'll Learn

- How to create a plugin manifest
- How to define plugin configuration
- How to register plugin routes
- How to package and deploy plugins

## Plugin Structure

```
my-plugin/
  manifest.json
  index.js
  config.json
  README.md
```

## Step 1: Create the Manifest

```json
{
  "name": "my-custom-plugin",
  "version": "1.0.0",
  "description": "A custom SmartCampus plugin",
  "author": "Your Name",
  "permissions": [
    "departments:read",
    "programs:read",
    "webhooks:manage"
  ],
  "hooks": [
    "department.created",
    "module.updated"
  ],
  "routes": [
    {
      "path": "/api/plugins/my-plugin/custom-endpoint",
      "method": "GET",
      "handler": "getCustomData"
    }
  ]
}
```

## Step 2: Implement the Plugin

```javascript
// index.js
module.exports = {
  name: 'my-custom-plugin',

  async onActivate(context) {
    console.log('Plugin activated');
    // Initialize resources
  },

  async onDeactivate(context) {
    console.log('Plugin deactivated');
    // Cleanup resources
  },

  async handleEvent(event, context) {
    switch (event.type) {
      case 'department.created':
        await this.processNewDepartment(event.data, context);
        break;
      case 'module.updated':
        await this.processModuleUpdate(event.data, context);
        break;
    }
  },

  async processNewDepartment(dept, context) {
    // Custom logic for new departments
    console.log(`Processing new department: ${dept.name}`);
    await context.notify('Plugin processed new department');
  },

  async processModuleUpdate(module, context) {
    // Custom logic for module updates
    console.log(`Processing module update: ${module.id}`);
  },

  // Custom route handler
  async getCustomData(req, res) {
    const data = await this.fetchCustomData();
    res.json({ data });
  }
};
```

## Step 3: Configuration

```json
// config.json
{
  "apiKey": {
    "type": "string",
    "description": "External API key for the plugin",
    "required": true,
    "secret": true
  },
  "webhookUrl": {
    "type": "string",
    "description": "Webhook URL for notifications",
    "required": false
  },
  "enabled": {
    "type": "boolean",
    "description": "Enable/disable the plugin",
    "default": true
  }
}
```

## Step 4: Install the Plugin

```typescript
// Upload and install via API
const plugin = await client.plugins.install({
  name: 'my-custom-plugin',
  config: {
    apiKey: 'your-external-api-key',
    webhookUrl: 'https://your-app.com/notifications'
  }
});

console.log('Plugin installed:', plugin.id);
```

## Step 5: Manage Plugins

```typescript
// List installed plugins
const plugins = await client.plugins.list();

// Enable/disable
await client.plugins.update(plugin.id, { enabled: true });

// Get plugin status
const status = await client.plugins.status(plugin.id);

// Uninstall
await client.plugins.uninstall(plugin.id);
```

## Best Practices

1. Declare minimal required permissions
2. Handle errors gracefully in event handlers
3. Use idempotent operations for webhook events
4. Test plugins in sandbox environment before production
5. Document configuration options clearly

## Next Steps

- [Tutorial 6: AI Integration](06-ai-integration.md)
- [Plugin System Design](../../docs/adr/005-plugin-system-design.md)
