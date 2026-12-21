package smarttask;

import java.util.List;

/**
 * FACADE (structural pattern): gives the controller one simple entry point
 * to the task-management subsystem. The subsystem details remain in TaskService.
 */
public class TaskManagementFacade {
    private final TaskService taskService;

    public TaskManagementFacade(TaskService taskService) {
        this.taskService = taskService;
    }

    public List<Task> getTasks(String filter, String search, String sort) {
        return taskService.getAllTasks(filter, search, sort);
    }

    public Task createTask(String title, String description, String priority,
                           String category, String dueDate) {
        return taskService.addTask(title, description, priority, category, dueDate);
    }

    public Task updateTask(int id, String title, String description, String priority,
                           String category, String dueDate) {
        return taskService.updateTask(id, title, description, priority, category, dueDate);
    }

    public Task setTaskCompleted(int id, boolean completed) {
        return taskService.setCompleted(id, completed);
    }

    public boolean deleteTask(int id) {
        return taskService.deleteTask(id);
    }
}
