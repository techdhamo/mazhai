package com.mazhai.tutorialcreator.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskStatus {
    private String taskId;
    private String taskType;
    private String status; // STARTED, RUNNING, COMPLETED, FAILED, STOPPED
    private List<String> messages;
    private List<String> errors;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int progress; // 0-100

    public TaskStatus(String taskId, String taskType, String status, List<String> messages) {
        this.taskId = taskId;
        this.taskType = taskType;
        this.status = status;
        this.messages = messages;
        this.errors = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.progress = 0;
    }

    public void addMessage(String message) {
        this.messages.add(message);
        this.updatedAt = LocalDateTime.now();
    }

    public void addError(String error) {
        this.errors.add(error);
        this.updatedAt = LocalDateTime.now();
    }

    public void setProgress(int progress) {
        this.progress = Math.min(100, Math.max(0, progress));
        this.updatedAt = LocalDateTime.now();
    }
}
