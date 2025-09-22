# Task Management API

A RESTful API built with Spring Boot for managing tasks. This project demonstrates core Java backend skills including:

- **Spring Boot Framework**
- **JPA/Hibernate** for database operations
- **RESTful API Design**
- **Data Validation**
- **Exception Handling**
- **Database Relationships**
- **Custom Queries**

## Features

- ✅ Create, Read, Update, Delete (CRUD) operations for tasks
- ✅ Task status management (PENDING, IN_PROGRESS, COMPLETED, CANCELLED)
- ✅ Priority levels (LOW, MEDIUM, HIGH, URGENT)
- ✅ Search functionality
- ✅ Task statistics
- ✅ Overdue task detection
- ✅ Data validation
- ✅ H2 in-memory database for development

## Tech Stack

- **Java 11**
- **Spring Boot 2.7.18**
- **Spring Data JPA**
- **H2 Database**
- **Maven**
- **Spring Security** (basic configuration)

## API Endpoints

### Tasks
- `GET /api/tasks` - Get all tasks
- `GET /api/tasks/{id}` - Get task by ID
- `POST /api/tasks` - Create new task
- `PUT /api/tasks/{id}` - Update task
- `DELETE /api/tasks/{id}` - Delete task

### Filtering & Search
- `GET /api/tasks/status/{status}` - Get tasks by status
- `GET /api/tasks/priority/{priority}` - Get tasks by priority
- `GET /api/tasks/overdue` - Get overdue tasks
- `GET /api/tasks/search?keyword={keyword}` - Search tasks by title

### Statistics
- `GET /api/tasks/statistics` - Get task statistics

## Running the Application

1. **Prerequisites:**
   - Java 11 or higher
   - Maven 3.6+

2. **Build and Run:**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

3. **Access the Application:**
   - API Base URL: `http://localhost:8081`
   - H2 Database Console: `http://localhost:8081/h2-console`
     - JDBC URL: `jdbc:h2:mem:taskdb`
     - Username: `sa`
     - Password: `password`

## Sample API Usage

### Create a Task
```bash
curl -X POST http://localhost:8081/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Complete project documentation",
    "description": "Write comprehensive documentation for the task management API",
    "priority": "HIGH",
    "dueDate": "2024-01-15T10:00:00"
  }'
```

### Get All Tasks
```bash
curl http://localhost:8081/api/tasks
```

### Update Task Status
```bash
curl -X PUT http://localhost:8081/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Complete project documentation",
    "description": "Write comprehensive documentation for the task management API",
    "priority": "HIGH",
    "status": "IN_PROGRESS",
    "dueDate": "2024-01-15T10:00:00"
  }'
```

## Project Structure

```
src/main/java/com/example/taskmanagement/
├── TaskManagementApiApplication.java    # Main application class
├── config/
│   └── SecurityConfig.java             # Security configuration
├── controller/
│   └── TaskController.java             # REST controller
├── dto/
│   └── TaskRequest.java                # Data Transfer Object
├── entity/
│   └── Task.java                       # JPA entity
├── repository/
│   └── TaskRepository.java             # Data access layer
└── service/
    └── TaskService.java                # Business logic layer
```

## Skills Demonstrated

1. **Object-Oriented Programming**: Proper use of classes, interfaces, and inheritance
2. **Spring Framework**: Dependency injection, annotations, and configuration
3. **Database Operations**: JPA entities, repositories, and custom queries
4. **RESTful API Design**: Proper HTTP methods, status codes, and response handling
5. **Data Validation**: Bean validation annotations and error handling
6. **Exception Handling**: Try-catch blocks and proper error responses
7. **Maven Build Tool**: Project structure and dependency management
8. **Testing**: Unit tests and integration tests (can be added)

## Future Enhancements

- User authentication and authorization
- Task categories and tags
- File attachments
- Email notifications
- Task assignment to users
- Advanced reporting and analytics
- Docker containerization
- Integration with external APIs

## Troubleshooting

### Port Already in Use
If you get "Port 8080 was already in use" error:
1. **Option 1**: Change the port in `application.properties`:
   ```properties
   server.port=8081
   ```
2. **Option 2**: Kill the process using port 8080:
   ```bash
   lsof -ti:8080 | xargs kill -9
   ```
3. **Option 3**: Use a different port when running:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
   ```
