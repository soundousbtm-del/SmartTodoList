package smarttask;

public class AllTasksFilter implements TaskFilterStrategy {
    public boolean matches(Task task) { return true; }
}
