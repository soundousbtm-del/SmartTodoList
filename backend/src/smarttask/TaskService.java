package smarttask;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class TaskService {
    private final List<Task> tasks;
    private final TaskStorage storage;
    private final TaskCreator taskCreator;

    // STRATEGY: interchangeable filtering and sorting algorithms.
    private final TaskFilterStrategy allFilter = new AllTasksFilter();
    private final TaskFilterStrategy activeFilter = new ActiveTasksFilter();
    private final TaskFilterStrategy completedFilter = new CompletedTasksFilter();
    private final TaskSortStrategy newestSort = new NewestFirstSort();
    private final TaskSortStrategy prioritySort = new PrioritySort();
    private final TaskSortStrategy dueDateSort = new DueDateSort();

    // OBSERVER: subscribers interested in changes to tasks.
    private final List<TaskObserver> observers = new CopyOnWriteArrayList<>();
    private int nextId;

    public TaskService(TaskStorage storage, TaskCreator taskCreator) {
        this.storage = storage;
        this.taskCreator = taskCreator;
        this.tasks = new ArrayList<>(storage.load());
        this.nextId = tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
    }

    public void addObserver(TaskObserver observer) {
        if (observer != null) observers.add(observer);
    }

    public void removeObserver(TaskObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(String action, Task task) {
        TaskEvent event = new TaskEvent(action, task);
        for (TaskObserver observer : observers) {
            try { observer.onTaskChanged(event); }
            catch (RuntimeException error) {
                System.err.println("A task observer failed: " + error.getMessage());
            }
        }
    }

    public synchronized List<Task> getAllTasks(String filter, String search, String sort) {
        TaskFilterStrategy filterStrategy = chooseFilter(filter);
        TaskSortStrategy sortStrategy = chooseSort(sort);
        List<Task> result = new ArrayList<>();
        String searchText = search == null ? "" : search.trim().toLowerCase();

        for (Task task : tasks) {
            String searchable = (task.getTitle() + " " + task.getDescription() + " "
                + task.getCategory()).toLowerCase();
            boolean matchesSearch = searchText.isEmpty() || searchable.contains(searchText);
            if (filterStrategy.matches(task) && matchesSearch) result.add(task);
        }
        sortStrategy.sort(result);
        return result;
    }

    private TaskFilterStrategy chooseFilter(String filter) {
        if ("active".equalsIgnoreCase(filter)) return activeFilter;
        if ("completed".equalsIgnoreCase(filter)) return completedFilter;
        return allFilter;
    }

    private TaskSortStrategy chooseSort(String sort) {
        if ("priority".equalsIgnoreCase(sort)) return prioritySort;
        if ("date".equalsIgnoreCase(sort)) return dueDateSort;
        return newestSort;
    }

    public synchronized Task addTask(String title, String description, String priority,
                                     String category, String dueDate) {
        validateTitle(title);
        // FACTORY METHOD: creation is delegated to the injected Creator.
        Task task = taskCreator.createTask(nextId++, title.trim(), safe(description),
            normalizePriority(priority), safe(category), safe(dueDate));
        tasks.add(task);
        save();
        notifyObservers("CREATED", task);
        return task;
    }

    public synchronized Task updateTask(int id, String title, String description,
                                        String priority, String category, String dueDate) {
        Task task = findById(id);
        if (task == null) return null;
        validateTitle(title);
        task.setTitle(title.trim());
        task.setDescription(safe(description));
        task.setPriority(normalizePriority(priority));
        task.setCategory(safe(category));
        task.setDueDate(safe(dueDate));
        save();
        notifyObservers("UPDATED", task);
        return task;
    }

    public synchronized Task setCompleted(int id, boolean completed) {
        Task task = findById(id);
        if (task == null) return null;
        task.setCompleted(completed);
        save();
        notifyObservers(completed ? "COMPLETED" : "REOPENED", task);
        return task;
    }

    public synchronized boolean deleteTask(int id) {
        Task task = findById(id);
        if (task == null) return false;
        tasks.remove(task);
        save();
        notifyObservers("DELETED", task);
        return true;
    }

    private Task findById(int id) {
        for (Task task : tasks) if (task.getId() == id) return task;
        return null;
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Task title cannot be empty.");
    }

    private String normalizePriority(String priority) {
        if ("high".equalsIgnoreCase(priority)) return "high";
        if ("low".equalsIgnoreCase(priority)) return "low";
        return "medium";
    }

    private String safe(String value) { return value == null ? "" : value.trim(); }
    private void save() { storage.save(tasks); }
}
