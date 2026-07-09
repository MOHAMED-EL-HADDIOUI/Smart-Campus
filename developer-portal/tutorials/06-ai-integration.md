# Tutorial 6: AI Integration

This tutorial covers integrating AI capabilities into your SmartCampus applications.

## What You'll Learn

- How to use the AI Gateway for LLM-powered features
- How to build intelligent search
- How to implement AI-driven analytics
- How to use the AI plugin system

## AI Gateway

The SmartCampus AI Gateway provides a unified interface for LLM operations:

```typescript
// Initialize AI client
const ai = client.ai;

// Generate a summary of department data
const summary = await ai.summarize({
  text: `Department ${dept.name} has ${dept.programs.length} programs 
         and ${dept.teachers.length} teachers.`,
  maxLength: 200
});

// Classify a document
const classification = await ai.classify({
  text: documentContent,
  categories: ['academic', 'administrative', 'financial']
});
```

## Intelligent Search

```typescript
// Semantic search across all entities
const results = await client.search.semantic({
  query: 'courses related to machine learning',
  filters: {
    type: ['module', 'program'],
    departmentId: 1
  },
  limit: 10
});

// Get AI-powered suggestions
const suggestions = await client.search.suggest({
  partial: 'algo',
  context: 'modules'
});
```

## AI-Driven Analytics

```typescript
// Predict enrollment trends
const predictions = await client.analytics.predict({
  metric: 'enrollment',
  programId: 1,
  periods: 6
});

// Detect anomalies in teaching hours
const anomalies = await client.analytics.detectAnomalies({
  metric: 'teachingHours',
  departmentId: 1,
  sensitivity: 0.95
});

// Generate insights
const insights = await client.analytics.insights({
  departmentId: 1,
  startDate: '2026-01-01',
  endDate: '2026-06-30'
});
```

## AI Plugin System

Build AI-powered plugins:

```javascript
// ai-plugin/manifest.json
{
  "name": "ai-scheduler",
  "version": "1.0.0",
  "permissions": [
    "modules:read",
    "teachers:read",
    "assignments:manage"
  ],
  "aiCapabilities": [
    "schedule-optimization",
    "conflict-detection"
  ]
}

// ai-plugin/index.js
module.exports = {
  async optimizeSchedule(context) {
    const modules = await context.api.modules.list();
    const teachers = await context.api.teachers.list();

    const optimized = await context.ai.optimize({
      modules,
      teachers,
      constraints: {
        maxHoursPerDay: 8,
        preferredTimeSlots: ['08:00-12:00', '14:00-18:00']
      }
    });

    return optimized.schedule;
  },

  async detectConflicts(assignments, context) {
    const conflicts = await context.ai.analyze({
      data: assignments,
      analysis: 'scheduling-conflicts'
    });

    return conflicts.items;
  }
};
```

## Natural Language Queries

```typescript
// Ask questions about your data
const answer = await client.ai.query({
  question: "Which department has the most teaching hours this semester?",
  context: {
    academicYear: 2026,
    period: "S1"
  }
});

console.log(answer.response);
console.log(answer.sources);
```

## Best Practices

1. Cache AI responses for repeated queries
2. Set appropriate timeouts for AI operations
3. Use AI features as augmentations, not replacements for human judgment
4. Monitor AI usage and costs
5. Handle AI service unavailability gracefully

## Next Steps

- [API Reference](../api-reference.md)
- [AI Gateway Design](../../docs/adr/004-ai-gateway-design.md)
- [Architecture Guide](../../ARCHITECTURE.md)
