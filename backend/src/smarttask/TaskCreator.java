
package smarttask;

/** Abstract Creator in the Factory Method pattern. */
public abstract class TaskCreator {

    public abstract Task createTask(int id, String title, String description,
                                    String priority, String category, String dueDate);
}
