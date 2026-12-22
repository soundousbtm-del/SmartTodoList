package smarttask;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8081;
        Path frontendDirectory = Path.of("frontend").toAbsolutePath().normalize();
        Path dataFile = Path.of("backend/data/tasks.dat").toAbsolutePath().normalize();

        TaskStorage storage = new TaskStorage(dataFile);
        TaskCreator taskCreator = new DefaultTaskCreator();
        TaskService taskService = new TaskService(storage, taskCreator);

        // OBSERVER: the model notifies both the console observer and the browser event hub.
        TaskEventHub eventHub = new TaskEventHub();
        taskService.addObserver(new ConsoleTaskObserver());
        taskService.addObserver(eventHub);

        // FACADE: controller communicates with the model through one simplified interface.
        TaskManagementFacade taskFacade = new TaskManagementFacade(taskService);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/tasks", new TaskHandler(taskFacade));
        server.createContext("/api/events", new TaskEventsHandler(eventHub));
        server.createContext("/", new StaticFileHandler(frontendDirectory));
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        System.out.println("Smart To-Do List is running at http://localhost:" + port);
        System.out.println("Press Ctrl+C to stop the server.");
    }
}
