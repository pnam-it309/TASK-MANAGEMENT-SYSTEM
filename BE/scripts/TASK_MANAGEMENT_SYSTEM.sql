CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(50) UNIQUE NOT NULL,
                       email VARCHAR(100) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       full_name VARCHAR(100),
                       avatar_url VARCHAR(255),
                       role ENUM('ADMIN', 'MANAGER', 'MEMBER') DEFAULT 'MEMBER',
                       timezone VARCHAR(50) DEFAULT 'UTC',
                       working_hours_start TIME DEFAULT '09:00:00',
                       working_hours_end TIME DEFAULT '17:00:00',
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE'
);
CREATE TABLE teams (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(100) NOT NULL,
                       description TEXT,
                       manager_id BIGINT,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       FOREIGN KEY (manager_id) REFERENCES users(id)
);
CREATE TABLE team_members (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              team_id BIGINT NOT NULL,
                              user_id BIGINT NOT NULL,
                              role ENUM('LEADER', 'MEMBER') DEFAULT 'MEMBER',
                              joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                              FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
                              FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                              UNIQUE KEY unique_team_member (team_id, user_id)
);
CREATE TABLE projects (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          name VARCHAR(100) NOT NULL,
                          description TEXT,
                          owner_id BIGINT NOT NULL,
                          team_id BIGINT,
                          color VARCHAR(7) DEFAULT '#3B82F6',
                          progress DECIMAL(5,2) DEFAULT 0.00,
                          start_date DATE,
                          end_date DATE,
                          status ENUM('PLANNING', 'IN_PROGRESS', 'ON_HOLD', 'COMPLETED', 'CANCELLED') DEFAULT 'PLANNING',
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          FOREIGN KEY (owner_id) REFERENCES users(id),
                          FOREIGN KEY (team_id) REFERENCES teams(id)
);
CREATE TABLE tasks (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       title VARCHAR(200) NOT NULL,
                       description TEXT,
                       project_id BIGINT,
                       assignee_id BIGINT,
                       reporter_id BIGINT NOT NULL,

    -- Thuộc tính ưu tiên và phân loại
                       priority ENUM('LOW', 'MEDIUM', 'HIGH', 'URGENT') DEFAULT 'MEDIUM',
                       task_type ENUM('TASK', 'BUG', 'FEATURE', 'IMPROVEMENT') DEFAULT 'TASK',
                       tags JSON, -- ['urgent', 'frontend', 'bug']

    -- Thuộc tính thời gian
                       due_date DATE,
                       estimated_hours DECIMAL(4,1),
                       actual_hours DECIMAL(4,1),
                       start_date DATE,
                       end_date DATE,

    -- Thuộc tính trạng thái
                       status ENUM('TODO', 'IN_PROGRESS', 'REVIEW', 'DONE', 'CANCELLED') DEFAULT 'TODO',
                       progress DECIMAL(5,2) DEFAULT 0.00,

    -- Tính toán độ ưu tiên (sử dụng cho thuật toán)
                       calculated_priority_score DECIMAL(5,2) DEFAULT 0.00,

    -- Metadata
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Khóa ngoại
                       FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
                       FOREIGN KEY (assignee_id) REFERENCES users(id),
                       FOREIGN KEY (reporter_id) REFERENCES users(id)
);
CREATE TABLE subtasks (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          task_id BIGINT NOT NULL,
                          title VARCHAR(200) NOT NULL,
                          description TEXT,
                          is_completed BOOLEAN DEFAULT FALSE,
                          position INT DEFAULT 0,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE
);
CREATE TABLE task_dependencies (
                                   id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                   task_id BIGINT NOT NULL,
                                   depends_on_task_id BIGINT NOT NULL,
                                   dependency_type ENUM('BLOCKS', 'RELATED_TO') DEFAULT 'BLOCKS',
                                   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                   FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,
                                   FOREIGN KEY (depends_on_task_id) REFERENCES tasks(id) ON DELETE CASCADE,
                                   CHECK (task_id != depends_on_task_id)
    );
CREATE TABLE task_comments (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               task_id BIGINT NOT NULL,
                               user_id BIGINT NOT NULL,
                               content TEXT NOT NULL,
                               attachments JSON, -- [{'url': '', 'name': ''}]
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,
                               FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE TABLE notifications (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               user_id BIGINT NOT NULL,
                               title VARCHAR(200) NOT NULL,
                               message TEXT NOT NULL,
                               type ENUM('TASK_ASSIGNED', 'DEADLINE_SOON', 'TASK_COMPLETED', 'MENTION', 'SYSTEM'),
                               related_entity_type ENUM('TASK', 'PROJECT', 'TEAM'),
                               related_entity_id BIGINT,
                               is_read BOOLEAN DEFAULT FALSE,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Index cho hiệu năng
CREATE INDEX idx_notifications_user_unread ON notifications(user_id, is_read);
CREATE INDEX idx_notifications_created_at ON notifications(created_at);
{
  "user_id": ObjectId,
  "date": ISODate,
  "metrics": {
    "tasks_created": Number,
    "tasks_completed": Number,
    "tasks_overdue": Number,
    "total_work_hours": Number,
    "avg_task_completion_time": Number,
    "productivity_score": Number
  },
  "created_at": ISODate
}
{
  "project_id": ObjectId,
  "period": "daily" | "weekly" | "monthly",
  "start_date": ISODate,
  "end_date": ISODate,
  "metrics": {
    "total_tasks": Number,
    "completed_tasks": Number,
    "completion_rate": Number,
    "avg_completion_time": Number,
    "team_velocity": Number
  }
}
{
  "date": ISODate,
  "trends": {
    "most_common_tags": [String],
    "avg_priority_score": Number,
    "common_blocking_issues": [String]
  }
}
# Cache user tasks
SETEX user:{userId}:tasks 300 [JSON data]

# Cache project details
SETEX project:{projectId}:details 600 [JSON data]

# Session management
SETEX session:{sessionId} 3600 [user data]

# Rate limiting
INCR rate_limit:{userId}:{endpoint}
EXPIRE rate_limit:{userId}:{endpoint} 60