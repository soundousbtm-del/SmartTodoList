package smarttask;

public interface TaskObserver {
    void onTaskChanged(TaskEvent event);
}
