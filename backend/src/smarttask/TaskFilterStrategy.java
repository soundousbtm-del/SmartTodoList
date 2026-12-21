package smarttask;

public interface TaskFilterStrategy {
    boolean matches(Task task);
}
