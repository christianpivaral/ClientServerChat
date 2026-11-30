package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * User 2: the server side of the chat.
 * Waits on localhost for User 1 to connect, then both sides can send and
 * receive messages at the same time.
 */
public class ServerView {

    public static final int CHAT_PORT = 7777;

    @FXML private Button button_send;
    @FXML private TextField tf_message;
    @FXML private ScrollPane sp_main;
    @FXML private VBox vbox_messages;

    private ServerSocket serverSocket;
    private Socket socket;
    private DataOutputStream out;

    @FXML
    public void initialize() {
        button_send.setOnAction(e -> sendMessage());
        tf_message.setOnAction(e -> sendMessage());   // Enter key also sends
        button_send.setDisable(true);                  // nothing to send to yet

        ChatBubbles.addInfo(vbox_messages, sp_main,
                "Waiting for User 1 on localhost:" + CHAT_PORT + "...");

        // Networking must never run on the JavaFX Application Thread,
        // or the window would freeze while it waits.
        Thread listener = new Thread(this::waitForClientAndListen, "chat-server");
        listener.setDaemon(true);
        listener.start();
    }

    private void waitForClientAndListen() {
        try {
            // Bind to localhost only, so the chat is never reachable from outside this computer
            serverSocket = new ServerSocket(CHAT_PORT, 1, InetAddress.getLoopbackAddress());
            socket = serverSocket.accept();
            out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            Platform.runLater(() -> {
                ChatBubbles.addInfo(vbox_messages, sp_main, "User 1 connected. Say hi!");
                button_send.setDisable(false);
            });

            // Keep reading until the other side disconnects
            while (true) {
                String message = in.readUTF();
                Platform.runLater(() -> ChatBubbles.addReceived(vbox_messages, sp_main, message));
            }
        } catch (IOException e) {
            Platform.runLater(() -> {
                ChatBubbles.addInfo(vbox_messages, sp_main, "Connection closed.");
                button_send.setDisable(true);
            });
        } finally {
            close();
        }
    }

    private void sendMessage() {
        String text = tf_message.getText().trim();
        if (text.isEmpty() || out == null) {
            return;
        }
        try {
            out.writeUTF(text);
            out.flush();
            ChatBubbles.addSent(vbox_messages, sp_main, text);
            tf_message.clear();
        } catch (IOException e) {
            ChatBubbles.addInfo(vbox_messages, sp_main, "Could not send: " + e.getMessage());
        }
    }

    /** Called when the window closes, and when the connection ends. */
    public void close() {
        try {
            if (socket != null) socket.close();
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {
            // already closed
        }
    }
}
