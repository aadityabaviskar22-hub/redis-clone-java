import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.InetSocketAddress;

public class RedisServer {

    private final int port;
    private final RedisStore store;

    // Constructor
    public RedisServer(int port) {

        this.port = port;
        this.store = new RedisStore();
    }

    // Start the Redis server
    public void start() {

        try (ServerSocket serverSocket = new ServerSocket()) {

            serverSocket.setReuseAddress(true);

            serverSocket.bind(new InetSocketAddress(port));

            System.out.println(
                    "Redis server started on port " + port);

            while (true) {

                // Accept incoming client connection
                Socket clientSocket = serverSocket.accept();

                // Create a handler for the client
                ClientHandler handler =
                        new ClientHandler(clientSocket, store);

                // Start a separate thread
                Thread clientThread = new Thread(handler);

                clientThread.start();
            }

        } catch (IOException e) {

            System.out.println(
                    "Server error: " + e.getMessage());
        }
    }
}