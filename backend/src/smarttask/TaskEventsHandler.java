package smarttask;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/** Controller endpoint that streams Observer notifications to the browser (Server-Sent Events). */
public class TaskEventsHandler implements HttpHandler {
    private final TaskEventHub eventHub;

    public TaskEventsHandler(TaskEventHub eventHub) { this.eventHub = eventHub; }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String clientId = eventHub.subscribe();
        BlockingQueue<String> queue = eventHub.getQueue(clientId);
        exchange.getResponseHeaders().set("Content-Type", "text/event-stream; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.getResponseHeaders().set("Connection", "keep-alive");
        exchange.sendResponseHeaders(200, 0);
        try (OutputStream output = exchange.getResponseBody()) {
            write(output, ": connected\n\n");
            while (!Thread.currentThread().isInterrupted()) {
                String event;
                try { event = queue.poll(20, TimeUnit.SECONDS); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                if (event == null) write(output, ": keep-alive\n\n");
                else write(output, "event: task-changed\ndata: " + event + "\n\n");
            }
        } catch (IOException disconnected) {
            // The browser closed the connection. Remove its subscription below.
        } finally {
            eventHub.unsubscribe(clientId);
            exchange.close();
        }
    }

    private void write(OutputStream output, String text) throws IOException {
        output.write(text.getBytes(StandardCharsets.UTF_8));
        output.flush();
    }
}
