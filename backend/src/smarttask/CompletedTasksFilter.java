package smarttask;

public class CompletedTasksFilter implements TaskFilterStrategy {
    public boolean matches(Task task) { return task.isCompleted(); }
}
