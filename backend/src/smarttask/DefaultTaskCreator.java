
package smarttask;

/** Concrete Creator that creates standard Task objects. */
public class DefaultTaskCreator extends TaskCreator {

    @Override
    public Task createTask(int id, String title, String description,
                           String priority, String category, String dueDate) {
        return new Task(id, title, description, priority, category, dueDate);
    }
}
