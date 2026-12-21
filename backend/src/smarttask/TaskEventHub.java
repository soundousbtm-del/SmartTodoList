package smarttask;

import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;


public class TaskEventHub implements TaskObserver {
    private final ConcurrentHashMap<String, BlockingQueue<String>> clients = new ConcurrentHashMap<>();

    public String subscribe() {
        String clientId = UUID.randomUUID().toString();
        clients.put(clientId, new LinkedBlockingQueue<>());
        return clientId;
    }

    public BlockingQueue<String> getQueue(String clientId) {
        return clients.get(clientId);
    }

    public void unsubscribe(String clientId) {
        clients.remove(clientId);
    }

    @Override
    public void onTaskChanged(TaskEvent event) {
        String message = "{\"action\":\"" + escape(event.getAction())
            + "\",\"taskId\":" + event.getTask().getId() + "}";
        for (BlockingQueue<String> queue : clients.values()) queue.offer(message);
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
