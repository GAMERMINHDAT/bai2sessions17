package model;

public class Task {
    private int id;
    private String taskName;
    private String status;

    public Task() {}

    public Task(int id, String taskName, String status) {
        this.id = id;
        this.taskName = taskName;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStatusIcon() {
        return status.equals("đã hoàn thành") ? "" : "";
    }

    @Override
    public String toString() {
        return String.format("| %-4d | %-50s | %-20s %s |",
                id, taskName, status, getStatusIcon());
    }
}