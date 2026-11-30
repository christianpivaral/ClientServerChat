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
import java.net.Socket;

/**
 * User 1: the client side of the chat.
 * Connects to User 2 on localhost, then both sides can send and receive
 * messages at the same time.
 */
public class ClientView {

    @FXML private Button button_send;
    @FXML private TextField tf_message;
    @FXML private ScrollPane sp_main;
    @FXML private VBox vbox_messages;

    private volatile boolean closed = false;
    private Socket socket;
    private DataOutputStream out;

    @FXML
    public void initialize() {
        button_send.setOnAction(e -> sendMessage());
        tf_message.setOnAction(e -> sendMessage());   // Enter key also sends
        button_send.setDisable(true);                  // not connected yet

        ChatBubbles.addInfo(vbox_messages, sp_main, "Connecting to User 2...");

        // Networking runs on its own thread so the window stays responsive
        Thread listener = new Thread(this::connectAndListen, "chat-client");
        listener.setDaemon(true);
        listener.start();
    }

    private void connectAndListen() {
        try {
            socket = connectWithRetry();
            if (socket == null) {
                return;   // window was closed before we connected
            }
            out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            Platform.runLater(() -> {
                ChatBubbles.addInfo(vbox_messages, sp_main, "Connected to User 2. Say hi!");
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

    /** User 1 may open before User 2, so keep trying once a second until the server is up. */
    private Socket connectWithRetry() {
        while (!closed) {
            try {
                return new Socket("localhost", ServerView.CHAT_PORT);
            } catch (IOException notReadyYet) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
        }
        return null;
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
        closed = true;
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
            // already closed
        }
    }
}
