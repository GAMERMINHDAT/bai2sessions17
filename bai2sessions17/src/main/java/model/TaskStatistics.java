package model;

public class TaskStatistics {
    private int totalTasks;
    private int completedTasks;
    private int pendingTasks;

    public TaskStatistics(int totalTasks, int completedTasks, int pendingTasks) {
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.pendingTasks = pendingTasks;
    }

    // Getters
    public int getTotalTasks() { return totalTasks; }
    public int getCompletedTasks() { return completedTasks; }
    public int getPendingTasks() { return pendingTasks; }

    public double getCompletionRate() {
        if (totalTasks == 0) return 0;
        return (double) completedTasks / totalTasks * 100;
    }
}