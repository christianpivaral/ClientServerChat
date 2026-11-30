package org.example.clientsevermsgexample;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Builds the message bubbles shown in both chat windows.
 * Sent messages appear on the right in blue, received ones on the left in gray.
 * Every method here must be called on the JavaFX Application Thread.
 */
public final class ChatBubbles {

    private ChatBubbles() {
    }

    public static void addSent(VBox box, ScrollPane scroll, String text) {
        add(box, scroll, text, Pos.CENTER_RIGHT,
                "-fx-background-color: #2f7ff0; -fx-text-fill: white;");
    }

    public static void addReceived(VBox box, ScrollPane scroll, String text) {
        add(box, scroll, text, Pos.CENTER_LEFT,
                "-fx-background-color: #e5e5ea; -fx-text-fill: black;");
    }

    public static void addInfo(VBox box, ScrollPane scroll, String text) {
        add(box, scroll, text, Pos.CENTER,
                "-fx-background-color: transparent; -fx-text-fill: gray; -fx-font-style: italic;");
    }

    private static void add(VBox box, ScrollPane scroll, String text, Pos side, String colors) {
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(260);
        bubble.setStyle(colors + " -fx-padding: 6 10 6 10; -fx-background-radius: 12;");

        HBox row = new HBox(bubble);
        row.setAlignment(side);
        row.setPadding(new Insets(4, 8, 4, 8));

        box.getChildren().add(row);
        // Scroll to the newest message once the layout has updated
        box.layout();
        scroll.setVvalue(1.0);
    }
}
