package com.example.taskmanagement.service;

import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class OverdueTaskEmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private TaskRepository taskRepository;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    /**
     * Check for overdue tasks and send email notification
     * @param recipientEmail Email address to send the notification to
     * @return Number of overdue tasks found
     */
    public int checkAndSendOverdueTaskEmail(String recipientEmail) {
        List<Task> overdueTasks = taskRepository.findOverdueTasks();
        
        if (overdueTasks.isEmpty()) {
            sendNoOverdueTasksEmail(recipientEmail);
            return 0;
        }
        
        sendOverdueTasksEmail(recipientEmail, overdueTasks);
        return overdueTasks.size();
    }
    
    /**
     * Send email with overdue tasks in table format
     */
    private void sendOverdueTasksEmail(String recipientEmail, List<Task> overdueTasks) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipientEmail);
        message.setSubject("🚨 Overdue Tasks Alert - " + overdueTasks.size() + " tasks need attention");
        
        String emailBody = buildOverdueTasksEmailBody(overdueTasks);
        message.setText(emailBody);
        
        try {
            mailSender.send(message);
            System.out.println("✅ Overdue tasks email sent successfully to: " + recipientEmail);
        } catch (Exception e) {
            System.err.println("❌ Failed to send overdue tasks email: " + e.getMessage());
            throw new RuntimeException("Failed to send email", e);
        }
    }
    
    /**
     * Send email when no overdue tasks are found
     */
    private void sendNoOverdueTasksEmail(String recipientEmail) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipientEmail);
        message.setSubject("✅ No Overdue Tasks Found");
        message.setText("Great news! There are currently no overdue tasks in the system.\n\n" +
                       "All tasks are either completed or not yet due.\n\n" +
                       "Keep up the good work! 🎉");
        
        try {
            mailSender.send(message);
            System.out.println("✅ No overdue tasks email sent successfully to: " + recipientEmail);
        } catch (Exception e) {
            System.err.println("❌ Failed to send no overdue tasks email: " + e.getMessage());
            throw new RuntimeException("Failed to send email", e);
        }
    }
    
    /**
     * Build the email body with overdue tasks in table format
     */
    private String buildOverdueTasksEmailBody(List<Task> overdueTasks) {
        StringBuilder emailBody = new StringBuilder();
        
        emailBody.append("🚨 OVERDUE TASKS ALERT\n");
        emailBody.append("=====================\n\n");
        emailBody.append("The following ").append(overdueTasks.size()).append(" task(s) are overdue and need immediate attention:\n\n");
        
        // Create table header
        emailBody.append("┌─────┬─────────────────────────────────────┬─────────────────┬─────────────┬─────────────────────┬─────────────────────┐\n");
        emailBody.append("│ ID  │ Title                               │ Priority        │ Status      │ Due Date            │ Created Date        │\n");
        emailBody.append("├─────┼─────────────────────────────────────┼─────────────────┼─────────────┼─────────────────────┼─────────────────────┤\n");
        
        // Add each overdue task as a table row
        for (Task task : overdueTasks) {
            String id = String.format("%-3d", task.getId());
            String title = truncateString(task.getTitle(), 35);
            String priority = String.format("%-15s", task.getPriority().toString());
            String status = String.format("%-11s", task.getStatus().toString());
            String dueDate = task.getDueDate() != null ? 
                task.getDueDate().format(DATE_FORMATTER) : "Not Set";
            String createdDate = task.getCreatedAt().format(DATE_FORMATTER);
            
            emailBody.append("│ ").append(id).append(" │ ");
            emailBody.append(String.format("%-35s", title)).append(" │ ");
            emailBody.append(priority).append(" │ ");
            emailBody.append(status).append(" │ ");
            emailBody.append(String.format("%-19s", dueDate)).append(" │ ");
            emailBody.append(String.format("%-19s", createdDate)).append(" │\n");
        }
        
        // Close table
        emailBody.append("└─────┴─────────────────────────────────────┴─────────────────┴─────────────┴─────────────────────┴─────────────────────┘\n\n");
        
        // Add summary and action items
        emailBody.append("📊 SUMMARY:\n");
        emailBody.append("• Total Overdue Tasks: ").append(overdueTasks.size()).append("\n");
        
        // Count by priority
        long urgentCount = overdueTasks.stream().filter(t -> t.getPriority() == Task.Priority.URGENT).count();
        long highCount = overdueTasks.stream().filter(t -> t.getPriority() == Task.Priority.HIGH).count();
        long mediumCount = overdueTasks.stream().filter(t -> t.getPriority() == Task.Priority.MEDIUM).count();
        long lowCount = overdueTasks.stream().filter(t -> t.getPriority() == Task.Priority.LOW).count();
        
        if (urgentCount > 0) emailBody.append("• URGENT Priority: ").append(urgentCount).append(" tasks\n");
        if (highCount > 0) emailBody.append("• HIGH Priority: ").append(highCount).append(" tasks\n");
        if (mediumCount > 0) emailBody.append("• MEDIUM Priority: ").append(mediumCount).append(" tasks\n");
        if (lowCount > 0) emailBody.append("• LOW Priority: ").append(lowCount).append(" tasks\n");
        
        emailBody.append("\n🎯 RECOMMENDED ACTIONS:\n");
        emailBody.append("1. Review the overdue tasks above\n");
        emailBody.append("2. Update task status to 'IN_PROGRESS' if work has started\n");
        emailBody.append("3. Update due dates if they need to be extended\n");
        emailBody.append("4. Prioritize URGENT and HIGH priority tasks\n");
        emailBody.append("5. Consider breaking down large tasks into smaller ones\n\n");
        
        emailBody.append("💡 TIP: You can manage these tasks through the Task Management API:\n");
        emailBody.append("• GET /api/tasks/overdue - View all overdue tasks\n");
        emailBody.append("• PUT /api/tasks/{id} - Update task status or due date\n");
        emailBody.append("• POST /api/tasks/check-overdue - Re-run this check\n\n");
        
        emailBody.append("---\n");
        emailBody.append("This is an automated alert from your Task Management System.\n");
        emailBody.append("Generated at: ").append(java.time.LocalDateTime.now().format(DATE_FORMATTER));
        
        return emailBody.toString();
    }
    
    /**
     * Truncate string to specified length and add ellipsis if needed
     */
    private String truncateString(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}


