import { SmartCampusClient, NotFoundError, ValidationError, RateLimitError } from '@smartcampus/sdk';

/**
 * Basic SmartCampus SDK example.
 *
 * Run: npx ts-node basic-example.ts
 */
async function main() {
  const client = new SmartCampusClient({
    baseUrl: 'http://localhost:8080/api',
    clientId: 'your-client-id',
    clientSecret: 'your-client-secret'
  });

  try {
    // 1. List departments
    console.log('=== Departments ===');
    const departments = await client.departments.list({ page: 0, size: 5 });
    for (const dept of departments.content) {
      console.log(`  [${dept.id}] ${dept.name} (${dept.code})`);
    }

    // 2. Create a department
    console.log('\n=== Create Department ===');
    const newDept = await client.departments.create({
      name: 'Artificial Intelligence',
      code: 'AI',
      description: 'Department of AI and Machine Learning'
    });
    console.log(`  Created: [${newDept.id}] ${newDept.name}`);

    // 3. Get department by ID
    console.log('\n=== Get Department ===');
    const dept = await client.departments.get(newDept.id);
    console.log(`  Name: ${dept.name}`);

    // 4. Update department
    console.log('\n=== Update Department ===');
    await client.departments.update(newDept.id, {
      description: 'Department of Artificial Intelligence and Data Science'
    });
    console.log('  Updated successfully');

    // 5. List programs
    console.log('\n=== Programs ===');
    const programs = await client.programs.list({ departmentId: dept.id });
    for (const program of programs.content) {
      console.log(`  [${program.id}] ${program.name}`);
    }

    // 6. Dashboard stats
    console.log('\n=== Dashboard Stats ===');
    const stats = await client.dashboard.getStats();
    console.log(`  Departments: ${stats.totalDepartments}`);
    console.log(`  Programs: ${stats.totalPrograms}`);
    console.log(`  Modules: ${stats.totalModules}`);
    console.log(`  Teachers: ${stats.totalTeachers}`);

    // 7. Search
    console.log('\n=== Search ===');
    const results = await client.search.query('computer science');
    console.log(`  Found ${results.total} results`);

    // 8. Export
    console.log('\n=== Export ===');
    const pdf = await client.export.departments('pdf');
    console.log(`  Generated PDF: ${pdf.length} bytes`);

    // 9. Cleanup
    console.log('\n=== Cleanup ===');
    await client.departments.delete(newDept.id);
    console.log('  Deleted department');

  } catch (error) {
    if (error instanceof NotFoundError) {
      console.error('Not found:', error.message);
    } else if (error instanceof ValidationError) {
      for (const detail of error.details) {
        console.error(`  Validation: ${detail.field} - ${detail.message}`);
      }
    } else if (error instanceof RateLimitError) {
      console.error(`Rate limited. Retry after: ${error.retryAfter}s`);
    } else {
      console.error('Error:', error);
    }
  }
}

main();
