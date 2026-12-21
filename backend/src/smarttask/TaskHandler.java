package smarttask;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskHandler implements HttpHandler {
    private final TaskManagementFacade taskFacade;

    public TaskHandler(TaskManagementFacade taskFacade) {
        this.taskFacade = taskFacade;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("GET".equalsIgnoreCase(method) && "/api/tasks".equals(path)) {
                Map<String, String> query = parsePairs(exchange.getRequestURI().getRawQuery());
                List<Task> tasks = taskFacade.getTasks(
                    query.getOrDefault("filter", "all"),
                    query.getOrDefault("search", ""),
                    query.getOrDefault("sort", "newest"));
                send(exchange, 200, tasksToJson(tasks));
                return;
            }

            if ("POST".equalsIgnoreCase(method) && "/api/tasks".equals(path)) {
                Map<String, String> data = readBody(exchange);
                Task task = taskFacade.createTask(data.get("title"), data.get("description"),
                    data.get("priority"), data.get("category"), data.get("dueDate"));
                send(exchange, 201, taskToJson(task));
                return;
            }

            String[] parts = path.split("/");
            if (parts.length == 4 && "api".equals(parts[1]) && "tasks".equals(parts[2])) {
                int id = Integer.parseInt(parts[3]);

                if ("PUT".equalsIgnoreCase(method)) {
                    Map<String, String> data = readBody(exchange);
                    if ("true".equals(data.get("action")) || "false".equals(data.get("action"))) {
                        Task task = taskFacade.setTaskCompleted(id, Boolean.parseBoolean(data.get("action")));
                        if (task == null) { sendError(exchange, 404, "Task not found."); return; }
                        send(exchange, 200, taskToJson(task));
                    } else {
                        Task task = taskFacade.updateTask(id, data.get("title"), data.get("description"),
                            data.get("priority"), data.get("category"), data.get("dueDate"));
                        if (task == null) { sendError(exchange, 404, "Task not found."); return; }
                        send(exchange, 200, taskToJson(task));
                    }
                    return;
                }

                if ("DELETE".equalsIgnoreCase(method)) {
                    if (!taskFacade.deleteTask(id)) { sendError(exchange, 404, "Task not found."); return; }
                    send(exchange, 200, "{\"message\":\"Task deleted.\"}");
                    return;
                }
            }

            sendError(exchange, 404, "Endpoint not found.");
        } catch (NumberFormatException e) {
            sendError(exchange, 400, "Invalid task ID.");
        } catch (IllegalArgumentException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, 500, "Something went wrong on the server.");
        } finally {
            exchange.close();
        }
    }

    private Map<String, String> readBody(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parsePairs(body);
    }

    private Map<String, String> parsePairs(String encoded) {
        Map<String, String> result = new HashMap<>();
        if (encoded == null || encoded.isBlank()) return result;
        for (String pair : encoded.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1
                ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            result.put(key, value);
        }
        return result;
    }

    private String tasksToJson(List<Task> tasks) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < tasks.size(); i++) {
            if (i > 0) json.append(",");
            json.append(taskToJson(tasks.get(i)));
        }
        return json.append("]").toString();
    }

    private String taskToJson(Task task) {
        return "{"
            + "\"id\":" + task.getId() + ","
            + "\"title\":\"" + escape(task.getTitle()) + "\","
            + "\"description\":\"" + escape(task.getDescription()) + "\","
            + "\"priority\":\"" + escape(task.getPriority()) + "\","
            + "\"category\":\"" + escape(task.getCategory()) + "\","
            + "\"dueDate\":\"" + escape(task.getDueDate()) + "\","
            + "\"completed\":" + task.isCompleted() + ","
            + "\"createdAt\":\"" + escape(task.getCreatedAt()) + "\""
            + "}";
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
            .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        send(exchange, status, "{\"error\":\"" + escape(message) + "\"}");
    }

    private void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }
}
