package ChatApp.client;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.Socket;

public class ChatClient extends JFrame {

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private boolean connected = false;

    private JTextArea chatArea;
    private JTextField inputField;
    private JTextField hostField;
    private JTextField portField;
    private JTextField usernameField;
    private JButton connectButton;
    private JButton sendButton;

    public ChatClient() {
        setTitle("Nani ChatApp");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        createMenuBar();
        createChatArea();
        createRightPanel();
        createBottomPanel();

        setVisible(true);
    }

    // ================= MENU BAR =================
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menu = new JMenu("Menu");
        JMenuItem disconnect = new JMenuItem("Disconnect");

        disconnect.addActionListener(e -> disconnect());

        menu.add(disconnect);
        menu.addSeparator();


        JMenu themeMenu = new JMenu("Theme");
        JMenuItem light = new JMenuItem("Light");
        JMenuItem dark = new JMenuItem("Dark");
        JMenuItem pink = new JMenuItem("Pink");

        light.addActionListener(e -> applyTheme(Color.WHITE, Color.BLACK));
        dark.addActionListener(e -> applyTheme(Color.GRAY, Color.WHITE));
        pink.addActionListener(e -> applyTheme(Color.PINK, Color.BLACK));

        themeMenu.add(light);
        themeMenu.add(dark);
        themeMenu.add(pink);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem manual = new JMenuItem("Manual");
        manual.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "Hello User 👋\n\n" +
                                "Nani ChatApp lets you chat with others a max of 50 friends.\n" +
                                "When entering the chat at first be sure to first add ur username or else we wouldnt know your joing us.\n" +
                                "connected on the same host and port.\n\n" +
                                "You can:\n" +
                                "- Change themes\n" +
                                "- Disconnect anytime",
                        "Manual",
                        JOptionPane.INFORMATION_MESSAGE));

        helpMenu.add(manual);

        menuBar.add(menu);
        menuBar.add(themeMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    // ================= CHAT AREA =================
    private void createChatArea() {
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        add(new JScrollPane(chatArea), BorderLayout.CENTER);
    }

    // ================= RIGHT PANEL =================
    private void createRightPanel() {
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        Dimension size = new Dimension(200, 28);

        hostField = new JTextField("localhost");
        portField = new JTextField("8000");
        usernameField = new JTextField();

        hostField.setMaximumSize(size);
        portField.setMaximumSize(size);
        usernameField.setMaximumSize(size);

        connectButton = new JButton("Connect");
        connectButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        connectButton.addActionListener(e -> connect());

        right.add(new JLabel("Hostname"));
        right.add(hostField);
        right.add(Box.createVerticalStrut(10));
        right.add(new JLabel("Port"));
        right.add(portField);
        right.add(Box.createVerticalStrut(10));
        right.add(new JLabel("Username"));
        right.add(usernameField);
        right.add(Box.createVerticalStrut(20));
        right.add(connectButton);

        add(right, BorderLayout.EAST);
    }

    // ================= SEND BAR (HIGHER) =================
    private void createBottomPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 30, 10));

        JPanel sendPanel = new JPanel(new BorderLayout(10, 0));

        inputField = new JTextField();
        sendButton = new JButton("Send");

        sendButton.addActionListener(e -> send());
        inputField.addActionListener(e -> send());

        sendPanel.add(inputField, BorderLayout.CENTER);
        sendPanel.add(sendButton, BorderLayout.EAST);

        wrapper.add(sendPanel, BorderLayout.CENTER);
        add(wrapper, BorderLayout.SOUTH);
    }

    // ================= CONNECT =================
    private void connect() {
        if (connected) return;

        String host = hostField.getText().trim();
        int port = Integer.parseInt(portField.getText().trim());
        String username = usernameField.getText().trim();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "username.");
            return;
        }

        try {
            System.out.println("Connecting to " + host + ":" + port );

            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String welcome = in.readLine();
            System.out.println(welcome);

            // Send username
            out.println(username);

            connected = true;
            chatArea.append("Connected. You can chat now.\n");

            new Thread(this::listen).start();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Connection failed:\n" + e.getMessage());
        }
    }

    // ================= LISTEN =================
    private void listen() {
        try {
            String msg;
            while ((msg = in.readLine()) != null) {
                chatArea.append(msg + "\n");
            }
        } catch (IOException e) {
            chatArea.append("Disconnected.\n");
        }
    }

    // ================= SEND =================
    private void send() {
        if (!connected) return;
        String msg = inputField.getText().trim();
        if (!msg.isEmpty()) {
            out.println(msg);
            inputField.setText("");
        }
    }

    // ================= DISCONNECT =================
    private void disconnect() {
        if (!connected) return;

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to disconnect?\nYou wont be able to chat anymore.",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "😄 hope you enjoyed the chat.\n ByeBye.");
            System.exit(0);
        }
    }

    // ================= THEME =================
    private void applyTheme(Color bg, Color fg) {
        chatArea.setBackground(bg);
        chatArea.setForeground(fg);
        inputField.setBackground(bg);
        inputField.setForeground(fg);
    }

    // ================= MAIN =================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatClient::new);
    }
}
