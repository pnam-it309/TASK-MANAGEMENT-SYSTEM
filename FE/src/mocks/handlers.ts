import { http, HttpResponse, delay } from 'msw';
import { faker } from '@faker-js/faker';

// Base URL handling if needed, though MSW usually intercepts by path matching
const API_URL = 'http://localhost:8080/api'; // Match your VITE_API_BASE_URL

// Mock Data Store (In-memory)
let tasks = Array.from({ length: 5 }).map(() => ({
  id: faker.string.uuid(),
  title: faker.company.catchPhrase(),
  status: faker.helpers.arrayElement(['TODO', 'IN_PROGRESS', 'DONE']),
  assigneeId: faker.string.uuid(),
}));

export const handlers = [
  // 1. Get Tasks
  http.get(`${API_URL}/tasks`, async () => {
    await delay(500); // Simulate network latency
    return HttpResponse.json(tasks);
  }),

  // 2. Update Task Status
  http.patch(`${API_URL}/tasks/:id`, async ({ params, request }) => {
    await delay(500); // Simulate network latency
    const { id } = params;
    const body = await request.json() as any;

    const taskIndex = tasks.findIndex((t) => t.id === id);
    if (taskIndex === -1) {
      return new HttpResponse(null, { status: 404 });
    }

    // Update the task in memory
    tasks[taskIndex] = { ...tasks[taskIndex], ...body };

    return HttpResponse.json(tasks[taskIndex]);
  }),

  // 3. User Me
  http.get(`${API_URL}/users/me`, async () => {
    await delay(300);
    return HttpResponse.json({
      id: '123-abc',
      username: 'demo_user',
      email: 'demo@example.com',
      roles: ['USER', 'MANAGER'],
    });
  }),
];
