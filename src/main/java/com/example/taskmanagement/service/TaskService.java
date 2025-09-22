package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.TaskRequest;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TaskService {
    
    @Autowired
    private TaskRepository taskRepository;
    
    // Create a new task
    public Task createTask(TaskRequest taskRequest) {
        Task task = new Task();
        task.setTitle(taskRequest.getTitle());
        task.setDescription(taskRequest.getDescription());
        task.setPriority(taskRequest.getPriority());
        
        if (taskRequest.getStatus() != null) {
            task.setStatus(taskRequest.getStatus());
        }
        
        if (taskRequest.getDueDate() != null) {
            task.setDueDate(taskRequest.getDueDate());
        }
        
        return taskRepository.save(task);
    }
    
    // Get all tasks
    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }
    
    // Get task by ID
    @Transactional(readOnly = true)
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }
    
    // Update task
    public Task updateTask(Long id, TaskRequest taskRequest) {
        Optional<Task> existingTask = taskRepository.findById(id);
        
        if (existingTask.isPresent()) {
            Task task = existingTask.get();
            task.setTitle(taskRequest.getTitle());
            task.setDescription(taskRequest.getDescription());
            task.setPriority(taskRequest.getPriority());
            
            if (taskRequest.getStatus() != null) {
                task.setStatus(taskRequest.getStatus());
            }
            
            if (taskRequest.getDueDate() != null) {
                task.setDueDate(taskRequest.getDueDate());
            }
            
            return taskRepository.save(task);
        }
        
        throw new RuntimeException("Task not found with id: " + id);
    }
    
    // Delete task
    public void deleteTask(Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
        } else {
            throw new RuntimeException("Task not found with id: " + id);
        }
    }
    
    // Get tasks by status
    @Transactional(readOnly = true)
    public List<Task> getTasksByStatus(Task.Status status) {
        return taskRepository.findByStatus(status);
    }
    
    // Get tasks by priority
    @Transactional(readOnly = true)
    public List<Task> getTasksByPriority(Task.Priority priority) {
        return taskRepository.findByPriority(priority);
    }
    
    // Get overdue tasks
    @Transactional(readOnly = true)
    public List<Task> getOverdueTasks() {
        return taskRepository.findOverdueTasks();
    }
    
    // Search tasks by title
    @Transactional(readOnly = true)
    public List<Task> searchTasksByTitle(String keyword) {
        return taskRepository.findByTitleContaining(keyword);
    }
    
    // Get task statistics
    @Transactional(readOnly = true)
    public TaskStatistics getTaskStatistics() {
        long totalTasks = taskRepository.count();
        long pendingTasks = taskRepository.countByStatus(Task.Status.PENDING);
        long inProgressTasks = taskRepository.countByStatus(Task.Status.IN_PROGRESS);
        long completedTasks = taskRepository.countByStatus(Task.Status.COMPLETED);
        long cancelledTasks = taskRepository.countByStatus(Task.Status.CANCELLED);
        
        return new TaskStatistics(totalTasks, pendingTasks, inProgressTasks, completedTasks, cancelledTasks);
    }
    
    // Inner class for statistics
    public static class TaskStatistics {
        private final long totalTasks;
        private final long pendingTasks;
        private final long inProgressTasks;
        private final long completedTasks;
        private final long cancelledTasks;
        
        public TaskStatistics(long totalTasks, long pendingTasks, long inProgressTasks, 
                            long completedTasks, long cancelledTasks) {
            this.totalTasks = totalTasks;
            this.pendingTasks = pendingTasks;
            this.inProgressTasks = inProgressTasks;
            this.completedTasks = completedTasks;
            this.cancelledTasks = cancelledTasks;
        }
        
        // Getters
        public long getTotalTasks() { return totalTasks; }
        public long getPendingTasks() { return pendingTasks; }
        public long getInProgressTasks() { return inProgressTasks; }
        public long getCompletedTasks() { return completedTasks; }
        public long getCancelledTasks() { return cancelledTasks; }
    }
}
