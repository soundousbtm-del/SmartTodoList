package smarttask;

public class ActiveTasksFilter implements TaskFilterStrategy {
    public boolean matches(Task task) { return !task.isCompleted(); }
}
