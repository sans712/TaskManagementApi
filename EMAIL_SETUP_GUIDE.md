# 📧 Overdue Task Email Notification Setup Guide

## 🚀 Quick Start

The overdue task email functionality has been successfully implemented! Here's how to set it up and use it:

## 📋 What's Been Added

1. **OverdueTaskEmailService** - Handles email sending with beautiful table formatting
2. **Manual Endpoint** - `POST /api/tasks/check-overdue` to trigger email checks
3. **Email Configuration** - Ready-to-use Gmail/Outlook SMTP settings
4. **Table Format** - Professional email layout with task details

## ⚙️ Email Setup (Choose One)

### Option 1: Gmail (Recommended)

1. **Enable 2-Factor Authentication** on your Gmail account
2. **Generate App Password**:
   - Go to Google Account Settings
   - Security → 2-Step Verification → App passwords
   - Generate password for "Mail"
3. **Update `application.properties`**:
   
   spring.mail.username=sanskritimishra0712@gmail.com
   spring.mail.password=yfeaeclxhajcsbkw
   

### Option 2: Outlook/Hotmail

1. **Update `application.properties`**:
   ```properties
   # Comment out Gmail config and uncomment these:
   spring.mail.host=smtp-mail.outlook.com
   spring.mail.username=your-email@outlook.com
   spring.mail.password=your-outlook-password
   ```

## 🎯 How to Use

### 1. Start Your Application
```bash
cd task-management-api
mvn spring-boot:run
```

### 2. Create Some Test Tasks
Use the existing API endpoints to create tasks with past due dates:
```bash
# Create an overdue task
curl -X POST http://localhost:8081/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Urgent Project Deadline",
    "description": "Complete the project report",
    "priority": "URGENT",
    "dueDate": "2023-01-01T10:00:00"
  }'
```

### 3. Trigger Overdue Task Check
```bash
# Check overdue tasks and send email
curl -X POST "http://localhost:8081/api/tasks/check-overdue?email=your-email@gmail.com"
```

### 4. Check Your Email! 📧
You'll receive a beautifully formatted email with:
- ✅ Table showing all overdue tasks
- 📊 Summary by priority level
- 🎯 Recommended actions
- 💡 API usage tips

## 📧 Email Format Preview

```
🚨 OVERDUE TASKS ALERT
=====================

The following 3 task(s) are overdue and need immediate attention:

┌─────┬─────────────────────────────────────┬─────────────────┬─────────────┬─────────────────────┬─────────────────────┐
│ ID  │ Title                               │ Priority        │ Status      │ Due Date            │ Created Date        │
├─────┼─────────────────────────────────────┼─────────────────┼─────────────┼─────────────────────┼─────────────────────┤
│ 1   │ Urgent Project Deadline            │ URGENT          │ PENDING     │ 2023-01-01 10:00    │ 2024-01-15 14:30    │
│ 2   │ Review Documentation               │ HIGH            │ PENDING     │ 2023-12-15 17:00    │ 2024-01-10 09:15    │
│ 3   │ Update User Manual                 │ MEDIUM          │ PENDING     │ 2023-11-30 16:00    │ 2024-01-05 11:45    │
└─────┴─────────────────────────────────────┴─────────────────┴─────────────┴─────────────────────┴─────────────────────┘

📊 SUMMARY:
• Total Overdue Tasks: 3
• URGENT Priority: 1 tasks
• HIGH Priority: 1 tasks
• MEDIUM Priority: 1 tasks

🎯 RECOMMENDED ACTIONS:
1. Review the overdue tasks above
2. Update task status to 'IN_PROGRESS' if work has started
3. Update due dates if they need to be extended
4. Prioritize URGENT and HIGH priority tasks
5. Consider breaking down large tasks into smaller ones
```

## 🔧 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/tasks/check-overdue?email=your@email.com` | Check overdue tasks and send email |
| `GET` | `/api/tasks/overdue` | Get list of overdue tasks (existing) |

## 🛠️ Troubleshooting

### Email Not Sending?
1. **Check credentials** in `application.properties`
2. **Verify app password** (Gmail) or regular password (Outlook)
3. **Check console logs** for error messages
4. **Test with a simple email** first

### No Overdue Tasks Found?
1. **Create tasks with past due dates**
2. **Ensure tasks are not COMPLETED**
3. **Check the `/api/tasks/overdue` endpoint**

### Application Won't Start?
1. **Check Maven dependencies**: `mvn clean install`
2. **Verify Java version** (requires Java 11+)
3. **Check port 8081** is available

## 🎉 Success!

Once configured, you can:
- ✅ Manually trigger overdue checks anytime
- ✅ Receive professional email notifications
- ✅ Track overdue tasks in table format
- ✅ Get actionable recommendations

**Happy task managing!** 🚀


