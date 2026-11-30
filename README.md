# Client/Server Messenger (JavaFX)

**Author:** Christian Pivaral, CSC 311 Advanced Programming

A real-time chat between two windows over a socket on **localhost**. Built on the ClientSeverMsgExample starter.

## How to run

1. Open the project in IntelliJ and let Maven load.
2. Run `NetworkApplication`, or from a terminal: `mvn clean javafx:run`
3. Expand the **Chat** section and click **User 2** (server), then **User 1** (client). Either order works; User 1 keeps retrying until User 2 is listening.
4. Type in either window and press **Send** or **Enter**. The message appears in the other window right away.

## How it works

| Class | Role |
|---|---|
| `ServerView` | User 2. Opens a `ServerSocket` on `localhost:7777` (loopback only) and waits for User 1 |
| `ClientView` | User 1. Connects to `localhost:7777` with a `Socket` |
| `ChatBubbles` | Draws sent messages on the right (blue) and received on the left (gray) |
| `MainController` | The **User 1** and **User 2** buttons open the two chat windows |

- Each side runs a background thread that loops on `readUTF()`, so messages arrive while you type.
- Incoming messages update the window through `Platform.runLater`, since only the JavaFX Application Thread may touch the UI.
- Messages are sent with `DataOutputStream.writeUTF`.
- Closing a window closes its socket and frees the port.
