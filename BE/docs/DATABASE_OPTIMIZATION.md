# Database Optimization Guide

This document outlines the database optimization strategies for the Task Management System.

## 1. Indexing Strategy

### Added Indexes

| Table | Indexed Columns | Type | Purpose |
|-------|-----------------|------|----------|
| tasks | project_id | BTREE | Speed up project-related queries |
| tasks | assignee_id, status | BTREE | Common filter for user tasks |
| tasks | due_date | BTREE | Sorting and filtering by due date |
| tasks | calculated_priority_score | BTREE | Sorting by priority |
| subtasks | task_id, is_completed | BTREE | Loading task subtasks |
| team_members | team_id, user_id | BTREE | Team membership lookups |
| projects | owner_id, status | BTREE | User's projects |
| task_dependencies | task_id, depends_on_task_id | BTREE | Dependency resolution |
| task_comments | task_id, created_at | BTREE | Loading task comments |
| notifications | user_id, is_read, created_at | BTREE | User notification queries |

### Full-Text Search
- Added full-text index on `tasks(title, description)` for efficient search
- Use `MATCH(title, description) AGAINST('search term')` for queries

## 2. Query Optimization

### Common Optimized Queries

1. **Get User's Tasks**
```sql
-- Before
SELECT * FROM tasks WHERE assignee_id = ?;

-- After (using covering index)
SELECT id, title, status, due_date, priority 
FROM tasks 
WHERE assignee_id = ? AND status = ?
ORDER BY due_date;
```

2. **Task Search**
```sql
-- Before
SELECT * FROM tasks 
WHERE title LIKE '%search%' OR description LIKE '%search%';

-- After (using full-text search)
SELECT * FROM tasks 
WHERE MATCH(title, description) AGAINST('search' IN NATURAL LANGUAGE MODE);
```

3. **Task Dependencies**
```sql
-- Get all dependencies for a task (including transitive)
WITH RECURSIVE task_deps AS (
    SELECT task_id, depends_on_task_id, 1 as level
    FROM task_dependencies
    WHERE task_id = ?
    
    UNION ALL
    
    SELECT td.task_id, d.depends_on_task_id, td.level + 1
    FROM task_dependencies d
    JOIN task_deps td ON d.task_id = td.depends_on_task_id
    WHERE td.level < 10  -- Prevent infinite recursion
)
SELECT DISTINCT t.*
FROM task_deps td
JOIN tasks t ON td.depends_on_task_id = t.id
ORDER BY td.level;
```

## 3. Read Replicas for Analytics

### Setup
1. **Primary Database**: Handles all write operations
2. **Read Replica 1**: Handles reporting and analytics queries
3. **Read Replica 2**: Handles dashboard and monitoring

### Configuration
```yaml
# application-analytics.yml
spring:
  datasource:
    url: jdbc:mysql://read-replica-1:3306/task_management
    username: analytics_user
    password: ${ANALYTICS_DB_PASSWORD}
    hikari:
      read-only: true
      connection-init-sql: SET SESSION TRANSACTION ISOLATION LEVEL READ UNCOMMITTED
```

## 4. Monitoring and Maintenance

### Key Metrics to Monitor
- Query response time
- Number of connections
- Cache hit ratio
- Replication lag
- Disk I/O

### Maintenance Scripts
```sql
-- Check for unused indexes
SELECT 
    t.TABLE_NAME,
    s.INDEX_NAME,
    s.COLUMN_NAME,
    s.SEQ_IN_INDEX,
    s2.max_columns,
    s.CARDINALITY
FROM INFORMATION_SCHEMA.STATISTICS s
INNER JOIN INFORMATION_SCHEMA.TABLES t 
    ON s.TABLE_SCHEMA = t.TABLE_SCHEMA 
    AND s.TABLE_NAME = t.TABLE_NAME
INNER JOIN (
    SELECT TABLE_NAME, INDEX_NAME, MAX(SEQ_IN_INDEX) AS max_columns
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = 'task_management'
    GROUP BY TABLE_NAME, INDEX_NAME
) s2 
    ON s.TABLE_NAME = s2.TABLE_NAME 
    AND s.INDEX_NAME = s2.INDEX_NAME
WHERE t.TABLE_SCHEMA = 'task_management'
AND t.TABLE_TYPE = 'BASE TABLE'
ORDER BY t.TABLE_NAME, s.INDEX_NAME, s.SEQ_IN_INDEX;

-- Find slow queries
SELECT * FROM mysql.slow_log 
WHERE start_time > NOW() - INTERVAL 1 DAY
ORDER BY query_time DESC
LIMIT 10;
```

## 5. Performance Tuning

### InnoDB Buffer Pool
```sql
-- Set to 50-70% of available RAM
SET GLOBAL innodb_buffer_pool_size=4294967296; -- 4GB
```

### Connection Pool
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      idle-timeout: 30000
      max-lifetime: 600000
      connection-timeout: 30000
```

## 6. Regular Maintenance

### Weekly
1. Analyze tables
2. Optimize fragmented tables
3. Update table statistics

### Monthly
1. Review and clean up old data
2. Review query performance
3. Update indexes based on query patterns

## 7. Backup Strategy

### Daily Backups
```bash
# Create daily backup
mysqldump -u root -p --single-transaction --routines --triggers \
  --events task_management > backup_$(date +%Y%m%d).sql

# Compress backup
gzip backup_$(date +%Y%m%d).sql
```

### Point-in-Time Recovery
```
# Enable binary logging
[mysqld]
log_bin = /var/log/mysql/mysql-bin.log
expire_logs_days = 7
```
