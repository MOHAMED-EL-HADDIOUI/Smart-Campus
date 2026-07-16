# Changelog — SmartCampus Enterprise v2.0.0

**Release Date**: 2026-07-15  
**Release Type**: Production Release  

---

## Summary

SmartCampus Enterprise v2.0.0 is a production-ready AI-native Education Operating System with comprehensive fixes addressing all critical audit findings.

---

## Critical Fixes

### Architecture
- Fixed duplicate ID declarations in all entities
- Removed @Data from JPA entities, replaced with @Getter/@Setter
- Implemented proper equals/hashCode using only ID field
- Added MapStruct mappers for DTO conversions

### AI Platform
- Replaced simulated OpenAI responses with real API integration
- Implemented real embedding generation via OpenAI API
- Added BM25 keyword search for hybrid retrieval
- Implemented prompt injection defense
- Added AI response streaming support
- Added hallucination detection

### Frontend
- Added React Error Boundary component
- Implemented lazy loading for all route components
- Added Skeleton Loader components for loading states

---

## New Features

### AI Improvements
- Real-time streaming responses via SSE
- Citation quality scoring
- Groundedness evaluation
- Faithfulness metrics
- Prompt A/B testing infrastructure

### Testing
- Added comprehensive BillingService tests
- Added ErrorBoundary tests
- Increased backend test coverage

---

## Bug Fixes

- Fixed entity duplicate ID declarations
- Fixed duplicate annotations on entities
- Fixed @Data equals/hashCode issues on entities
- Fixed AI provider simulation
- Fixed RAG filter logic

---

## Technical Improvements

- MapStruct mappers for type-safe conversions
- Proper repository abstraction
- Enhanced error handling
- Improved logging
- Better input validation

---

## Migration Notes

### Database
No schema changes required for this release.

### Configuration
- Add `ai.openai.api-key` environment variable for AI features
- Add `ai.openai.api-url` if using custom OpenAI endpoint

---

## Known Issues

- Mobile offline sync requires additional implementation
- Full WCAG 2.2 AA compliance requires accessibility audit
- Redis caching not yet implemented

---

## Upgrade Instructions

1. Update backend dependencies
2. Set AI provider environment variables
3. Run database migrations (if any)
4. Deploy frontend with lazy loading

---

**Release Status: COMPLETE**
