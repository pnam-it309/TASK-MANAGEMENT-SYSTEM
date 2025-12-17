-- =============================================
-- Database Optimization Script
-- Task Management System
-- =============================================

-- =============================================
-- 1. Add Missing Indexes
-- =============================================

-- Indexes for tasks table
CREATE INDEX idx_tasks_project_id ON tasks(project_id);
CREATE INDEX idx_tasks_assignee_id ON tasks(assignee_id);
CREATE INDEX idx_tasks_reporter_id ON tasks(reporter_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_priority ON tasks(priority);
CREATE INDEX idx_tasks_due_date ON tasks(due_date);
CREATE INDEX idx_tasks_calculated_priority_score ON tasks(calculated_priority_score);
CREATE INDEX idx_tasks_created_at ON tasks(created_at);

-- Composite index for common task filtering
CREATE INDEX idx_tasks_assignee_status ON tasks(assignee_id, status);
CREATE INDEX idx_tasks_project_status ON tasks(project_id, status);

-- Indexes for subtasks
CREATE INDEX idx_subtasks_task_id ON subtasks(task_id);
CREATE INDEX idx_subtasks_is_completed ON subtasks(is_completed);

-- Indexes for team_members
CREATE INDEX idx_team_members_team_id ON team_members(team_id);
CREATE INDEX idx_team_members_user_id ON team_members(user_id);

-- Indexes for projects
CREATE INDEX idx_projects_owner_id ON projects(owner_id);
CREATE INDEX idx_projects_team_id ON projects(team_id);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_projects_end_date ON projects(end_date);

-- Indexes for task_dependencies
CREATE INDEX idx_task_dependencies_task_id ON task_dependencies(task_id);
CREATE INDEX idx_task_dependencies_depends_on_id ON task_dependencies(depends_on_task_id);

-- Indexes for task_comments
CREATE INDEX idx_task_comments_task_id ON task_comments(task_id);
CREATE INDEX idx_task_comments_user_id ON task_comments(user_id);
CREATE INDEX idx_task_comments_created_at ON task_comments(created_at);

-- Indexes for notifications
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_created_at ON notifications(created_at);
CREATE INDEX idx_notifications_is_read ON notifications(is_read);
CREATE INDEX idx_notifications_related_entity ON notifications(related_entity_type, related_entity_id);

-- =============================================
-- 2. Optimize Existing Queries
-- =============================================

-- Example of optimizing a common query: Getting user's tasks with status
-- Before:
-- SELECT * FROM tasks WHERE assignee_id = ? AND status = ?;
-- After optimization (using covering index):
CREATE INDEX idx_covering_user_tasks ON tasks(assignee_id, status, id, title, due_date, priority);

-- Optimize task search query
-- Before:
-- SELECT * FROM tasks WHERE title LIKE '%search_term%' OR description LIKE '%search_term%';
-- After (using full-text search):
ALTER TABLE tasks ADD FULLTEXT idx_ft_task_search (title, description);
-- Then use: SELECT * FROM tasks WHERE MATCH(title, description) AGAINST('search_term' IN NATURAL LANGUAGE MODE);

-- =============================================
-- 3. Read Replica Setup (for MySQL 8.0+)
-- =============================================

-- On the primary server (in my.cnf):
-- [mysqld]
-- server-id = 1
-- log_bin = mysql-bin
-- binlog_format = ROW
-- binlog_row_image = FULL
-- binlog_do_db = task_management
-- 
-- On the replica server:
-- [mysqld]
-- server-id = 2
-- relay-log = mysql-relay-bin
-- log_bin = mysql-bin
-- binlog_format = ROW
-- read_only = 1
-- replicate_do_db = task_management

-- Create replication user on primary:
-- CREATE USER 'repl'@'%' IDENTIFIED WITH mysql_native_password BY 'password';
-- GRANT REPLICATION SLAVE ON *.* TO 'repl'@'%';
-- FLUSH PRIVILEGES;

-- On replica:
-- CHANGE MASTER TO
--   MASTER_HOST='primary_host',
--   MASTER_USER='repl',
--   MASTER_PASSWORD='password',
--   MASTER_LOG_FILE='mysql-bin.000001',
--   MASTER_LOG_POS= 107;
-- START SLAVE;

-- =============================================
-- 4. Partitioning for Large Tables
-- =============================================

-- Example: Partition tasks by creation date (useful for archiving old tasks)
-- ALTER TABLE tasks 
-- PARTITION BY RANGE (YEAR(created_at)) (
--     PARTITION p_2022 VALUES LESS THAN (2023),
--     PARTITION p_2023 VALUES LESS THAN (2024),
--     PARTITION p_2024 VALUES LESS THAN (2025),
--     PARTITION p_future VALUES LESS THAN MAXVALUE
-- );

-- =============================================
-- 5. Query Analysis and Optimization
-- =============================================

-- Enable slow query logging (in my.cnf):
-- slow_query_log = 1
-- slow_query_log_file = /var/log/mysql/mysql-slow.log
-- long_query_time = 1

-- Analyze slow queries:
-- mysqldumpslow -s t /var/log/mysql/mysql-slow.log

-- =============================================
-- 6. Regular Maintenance
-- =============================================

-- Add to crontab (runs weekly):
-- 0 3 * * 0 mysql -u root -p -e "ANALYZE TABLE tasks, users, projects, teams, task_comments, notifications;"
-- 0 4 * * 0 mysql -u root -p -e "OPTIMIZE TABLE tasks, users, projects, teams, task_comments, notifications;"

-- =============================================
-- 7. Connection Pooling Configuration
-- =============================================

-- In application.yml for each service:
-- spring:
--   datasource:
--     hikari:
--       maximum-pool-size: 20
--       minimum-idle: 5
--       idle-timeout: 30000
--       max-lifetime: 600000
--       connection-timeout: 30000
--       leak-detection-threshold: 60000

-- =============================================
-- 8. Monitoring and Alerting
-- =============================================

-- Enable performance schema (in my.cnf):
-- [mysqld]
-- performance_schema = ON

-- Monitor long-running transactions:
-- SELECT * FROM performance_schema.events_statements_summary_by_digest 
-- ORDER BY SUM_TIMER_WAIT DESC LIMIT 10;

-- Monitor table usage:
-- SELECT * FROM sys.schema_table_statistics 
-- WHERE table_schema = 'task_management' 
-- ORDER BY rows_fetched + rows_inserted + rows_updated + rows_deleted DESC;

-- =============================================
-- 9. Recommended Configuration Parameters
-- =============================================

-- [mysqld]
-- innodb_buffer_pool_size = 4G  # 50-70% of available RAM
-- innodb_buffer_pool_instances = 4
-- innodb_log_file_size = 1G
-- innodb_flush_log_at_trx_commit = 1  # For ACID compliance
-- sync_binlog = 1  # For durability
-- innodb_flush_method = O_DIRECT
-- innodb_file_per_table = ON
-- innodb_io_capacity = 2000
-- innodb_io_capacity_max = 4000
-- innodb_read_io_threads = 8
-- innodb_write_io_threads = 8
-- table_open_cache = 4000
-- table_definition_cache = 2000
-- max_connections = 200
-- thread_cache_size = 100
-- query_cache_type = 0  # Disable query cache in MySQL 8.0+
-- log_queries_not_using_indexes = 1
