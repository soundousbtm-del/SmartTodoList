package smarttask;

import java.util.Comparator;
import java.util.List;

public class DueDateSort implements TaskSortStrategy {
    public void sort(List<Task> tasks) {
        tasks.sort(Comparator.comparing(Task::getDueDate,
            Comparator.nullsLast(String::compareTo)));
    }
}
