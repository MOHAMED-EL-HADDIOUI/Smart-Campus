# ADR-005: Plugin System Design

**Status:** Accepted  
**Date:** 2026-07-07  
**Deciders:** SmartCampus Architecture Team

## Context

SmartCampus needs to support custom extensions built by third-party developers, university IT teams, and internal teams without modifying the core platform.

## Decision

We implement a **Plugin System** with manifest-based configuration, event-driven hooks, and sandboxed execution.

### Plugin Architecture

```
┌─────────────────────────────────────────────────┐
│                 Plugin Manager                   │
│  ┌──────────┐ ┌──────────┐ ┌──────────────────┐│
│  │ Plugin   │ │ Plugin   │ │  Plugin          ││
│  │ Registry │ │ Loader   │ │  Sandbox         ││
│  └──────────┘ └──────────┘ └──────────────────┘│
├─────────────────────────────────────────────────┤
│              Plugin Lifecycle                    │
│  activate → configure → hook → deactivate       │
├─────────────────────────────────────────────────┤
│              Plugin API                          │
│  ┌──────────┐ ┌──────────┐ ┌──────────────────┐│
│  │ Event    │ │ Data     │ │  Route           ││
│  │ Hooks    │ │ Access   │ │  Registration    ││
│  └──────────┘ └──────────┘ └──────────────────┘│
└─────────────────────────────────────────────────┘
```

### Plugin Manifest

```json
{
  "name": "my-plugin",
  "version": "1.0.0",
  "description": "Plugin description",
  "author": "Author Name",
  "permissions": [
    "departments:read",
    "webhooks:manage"
  ],
  "hooks": ["department.created"],
  "routes": [
    {
      "path": "/api/plugins/my-plugin/endpoint",
      "method": "GET",
      "handler": "handleRequest"
    }
  ],
  "config": {
    "apiKey": { "type": "string", "required": true, "secret": true }
  }
}
```

### Plugin Lifecycle

| Phase | Description |
|-------|-------------|
| `install` | Upload manifest, validate permissions |
| `activate` | Initialize plugin, register hooks |
| `configure` | Apply user configuration |
| `hook` | Execute on registered events |
| `deactivate` | Cleanup resources |
| `uninstall` | Remove plugin data |

### Security Model

1. **Permission Declaration** - Plugins declare required permissions in manifest
2. **Approval Workflow** - Platform admin approves permission requests
3. **Sandboxed Execution** - Plugins run in isolated context
4. **API Scope** - Only declared permissions are accessible
5. **Audit Logging** - All plugin API calls are logged

### Data Access

```javascript
// Plugin API access - only declared permissions work
module.exports = {
  async handleEvent(event, context) {
    // Allowed: departments:read
    const depts = await context.api.departments.list();

    // Blocked: departments:write (not declared)
    await context.api.departments.create({}); // throws PermissionDenied
  }
};
```

## Consequences

### Positive
- Extensibility without core modification
- Third-party developer ecosystem
- Controlled security boundary
- Easy to install/uninstall

### Negative
- Plugin performance affects platform
- Need to handle plugin failures gracefully
- Version compatibility management
- Debugging plugin issues is complex

## Plugin Registry

| Plugin | Description | Status |
|--------|-------------|--------|
| `analytics-export` | Advanced analytics export | Built-in |
| `email-notifications` | Email webhook notifications | Built-in |
| `calendar-sync` | Google Calendar integration | Community |
| `ldap-auth` | LDAP/Active Directory auth | Enterprise |

## References

- [SmartCampus Marketplace](../../MARKETPLACE.md)
- [Plugin Architecture - WordPress](https://developer.wordpress.org/plugins/)
- [VS Code Extension API](https://code.visualstudio.com/api)
