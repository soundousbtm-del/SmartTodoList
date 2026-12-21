package smarttask;

/** Factory used by TaskService to create Task objects. */
public class TaskCreator {
    public Task createTask(int id, String title, String description,
                           String priority, String category, String dueDate) {
        return new Task(id, title, description, priority, category, dueDate);
    }
}
