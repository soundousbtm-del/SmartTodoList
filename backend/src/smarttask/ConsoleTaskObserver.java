package smarttask;

// Concrete Observer: prints task changes in the Java server console.
public class ConsoleTaskObserver implements TaskObserver {
    public void onTaskChanged(TaskEvent event) {
        Task task = event.getTask();
        System.out.println("[TASK EVENT] " + event.getAction()
            + " | id=" + task.getId() + " | title=\"" + task.getTitle() + "\"");
    }
}
