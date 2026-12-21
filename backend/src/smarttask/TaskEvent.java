package smarttask;

public class TaskEvent {
    private final String action;
    private final Task task;

    public TaskEvent(String action, Task task) {
        this.action = action;
        this.task = task;
    }

    public String getAction() { return action; }
    public Task getTask() { return task; }
}
