# Task Management System Documentation

This document provides guidelines and standards for documenting the Task Management System.

## API Documentation

The system uses OpenAPI 3.0 for API documentation. The API documentation is automatically generated and can be accessed at:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`

## JavaDoc Guidelines

### Class-level Documentation
```java
/**
 * Provides functionality for managing tasks in the system.
 * This service handles CRUD operations for tasks and their associated operations.
 * 
 * @author Developer Name
 * @version 1.0
 * @since 2025-01-01
 */
@Service
public class TaskService {
    // class implementation
}
```

### Method-level Documentation
```java
/**
 * Creates a new task with the provided details.
 *
 * @param taskDto The DTO containing task details
 * @param createdBy The ID of the user creating the task
 * @return The created task DTO
 * @throws ResourceNotFoundException if the assignee or project is not found
 * @throws AccessDeniedException if the user doesn't have permission to create tasks
 */
public TaskDto createTask(CreateTaskDto taskDto, Long createdBy) {
    // method implementation
}
```

### Field-level Documentation
```java
/**
 * Maximum number of tasks that can be assigned to a user.
 * Default value is 10.
 */
@Value("${task.max-assignments:10}")
private int maxTaskAssignments;
```

## Architecture Decision Records (ADRs)

ADRs are stored in the `docs/adr` directory. Each ADR follows this template:

```markdown
# [Short title of the ADR]

## Status
[Proposed | Accepted | Deprecated | Superseded]

## Context
[The issue or problem that led to this decision]

## Decision
[The change we're proposing or have agreed to implement]

## Consequences
[What becomes easier or more difficult to do and any risks introduced]

## Alternatives Considered
[Alternative solutions that were considered and why they were not chosen]
```

## Code Style

- Use 4 spaces for indentation
- Follow Java naming conventions
- Keep methods small and focused (max 20-30 lines)
- Add meaningful comments for complex logic
- Use meaningful variable and method names

## Branching Strategy

- `main` - Production-ready code
- `develop` - Integration branch for features
- `feature/*` - New features
- `bugfix/*` - Bug fixes
- `hotfix/*` - Critical production fixes

## Commit Message Format

```
<type>(<scope>): <subject>

[optional body]

[optional footer(s)]
```

### Types:
- feat: A new feature
- fix: A bug fix
- docs: Documentation only changes
- style: Changes that do not affect the meaning of the code
- refactor: A code change that neither fixes a bug nor adds a feature
- test: Adding missing tests or correcting existing tests
- chore: Changes to the build process or auxiliary tools

Example:
```
feat(task): add due date validation

Add validation to ensure task due dates are in the future.

Closes #123
```
