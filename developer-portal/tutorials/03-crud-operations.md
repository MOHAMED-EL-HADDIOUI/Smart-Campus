# Tutorial 3: CRUD Operations

This tutorial covers Create, Read, Update, and Delete operations for all SmartCampus resources.

## What You'll Learn

- How to perform CRUD operations on departments, programs, and modules
- How to use pagination and filtering
- How to handle validation errors
- How to use bulk operations

## Departments

### Create

```typescript
const dept = await client.departments.create({
  name: 'Computer Science',
  code: 'CS',
  description: 'Department of Computer Science'
});
```

### Read

```typescript
// Get by ID
const dept = await client.departments.get(1);

// List with pagination
const departments = await client.departments.list({
  page: 0,
  size: 10,
  sort: 'name,asc'
});

// Search
const results = await client.departments.list({
  search: 'computer'
});
```

### Update

```typescript
await client.departments.update(1, {
  name: 'Computer Science & Engineering',
  description: 'Updated description'
});
```

### Delete

```typescript
await client.departments.delete(1);
```

## Programs

### Create with Department Reference

```typescript
const program = await client.programs.create({
  name: 'License Informatique',
  code: 'LI',
  departmentId: dept.id,
  level: 'LICENCE'
});
```

### List Programs by Department

```typescript
const programs = await client.programs.list({
  departmentId: 1,
  page: 0,
  size: 20
});
```

## Modules

### Create with Program Reference

```typescript
const module = await client.modules.create({
  name: 'Algorithms & Data Structures',
  code: 'ALG101',
  description: 'Introduction to algorithms',
  programId: program.id
});
```

### Get Module with Elements

```typescript
const moduleDetail = await client.modules.get(1, { include: 'elements' });
console.log(moduleDetail.elements);
```

## Bulk Operations

### Bulk Create

```typescript
const result = await client.bulk.departments({
  operation: 'create',
  items: [
    { name: 'Dept 1', code: 'D1' },
    { name: 'Dept 2', code: 'D2' },
    { name: 'Dept 3', code: 'D3' }
  ]
});

console.log(`Created: ${result.created}, Failed: ${result.failed}`);
```

## Validation Error Handling

```typescript
try {
  await client.departments.create({ name: '', code: '' });
} catch (error) {
  if (error instanceof ValidationError) {
    error.details.forEach(d => {
      console.log(`${d.field}: ${d.message}`);
    });
  }
}
```

## Next Steps

- [Tutorial 4: Webhooks](04-webhooks.md)
- [Tutorial 5: Plugins](05-plugins.md)
- [API Reference](../api-reference.md)
