package smarttask;

import java.util.Comparator;
import java.util.List;

public class NewestFirstSort implements TaskSortStrategy {
    public void sort(List<Task> tasks) {
        tasks.sort(Comparator.comparingInt(Task::getId).reversed());
    }
}
