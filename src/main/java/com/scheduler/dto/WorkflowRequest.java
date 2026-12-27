package com.scheduler.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;

public class WorkflowRequest {

    @NotBlank(message = "Workflow name is required")
    private String name;

    private String description;

    @NotEmpty(message = "Workflow must contain at least one task")
    @Valid
    private List<WorkflowTask> tasks = new ArrayList<>();

    public static class WorkflowTask {
        @NotBlank(message = "Task key is required")
        private String taskKey;

        private String payload;

        private Integer maxRetries = 3;

        private Integer timeoutSeconds = 300;

        private List<String> dependsOn = new ArrayList<>();

        public String getTaskKey() { return taskKey; }
        public void setTaskKey(String taskKey) { this.taskKey = taskKey; }
        public String getPayload() { return payload; }
        public void setPayload(String payload) { this.payload = payload; }
        public Integer getMaxRetries() { return maxRetries; }
        public void setMaxRetries(Integer maxRetries) { this.maxRetries = maxRetries; }
        public Integer getTimeoutSeconds() { return timeoutSeconds; }
        public void setTimeoutSeconds(Integer timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
        public List<String> getDependsOn() { return dependsOn; }
        public void setDependsOn(List<String> dependsOn) { this.dependsOn = dependsOn; }
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<WorkflowTask> getTasks() { return tasks; }
    public void setTasks(List<WorkflowTask> tasks) { this.tasks = tasks; }
}
