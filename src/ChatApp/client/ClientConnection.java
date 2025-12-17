package ChatApp.client;

import java.io.*;
import java.net.Socket;

public class ClientConnection {

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Thread readerThread;

    public void connect(String host, int port, String username, MessageListener listener) throws IOException {
        socket = new Socket(host, port);

        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // read welcome line first
        in.readLine();

        // send username
        out.println(username);

        // start message reading thread
        readerThread = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    listener.onMessageReceived(line);
                }
            } catch (IOException ignored) {
            }
            listener.onDisconnected();
        });

        readerThread.start();
    }

    public void send(String msg) {
        if (out != null) out.println(msg);
    }

    public void disconnect() {
        try { socket.close(); } catch (Exception ignored) {}
    }
}
