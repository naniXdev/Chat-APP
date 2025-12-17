package ChatApp.Server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;

public class ChatServer {

    public static final int PORT = 8000;
    private final ExecutorService pool;
    private final UserRegestery registry;

    public ChatServer(int maxClients) {
        pool = Executors.newFixedThreadPool(maxClients);
        registry = new UserRegestery();
    }

    public void start() {
        System.out.println("ChatServer running on " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("Connection from " + client.getRemoteSocketAddress());

                pool.execute(new ClientSide(client, registry));
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new ChatServer(50).start();
    }
}