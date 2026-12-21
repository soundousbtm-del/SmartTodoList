package smarttask;

import java.util.Comparator;
import java.util.List;

public class PrioritySort implements TaskSortStrategy {
    public void sort(List<Task> tasks) {
        tasks.sort(Comparator.comparingInt(task -> {
            if ("high".equalsIgnoreCase(task.getPriority())) return 1;
            if ("medium".equalsIgnoreCase(task.getPriority())) return 2;
            return 3;
        }));
    }
}
