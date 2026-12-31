package exe3KnockKnock;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Supplier;

public class KnockKnockServer {
    public static final int KNOCK_KNOCK_PORT = 4444;
    public static final int RUPPIN_REG_PORT = 4445;

    public static void main(String[] args) {
        ClientManager clientManager = new ClientManager();

        startPortListener(KNOCK_KNOCK_PORT, KnockKnockProtocol::new);
        startPortListener(RUPPIN_REG_PORT, () -> new RuppinRegistrationProtocol(clientManager));
    }

    private static void startPortListener(int port, Supplier<Protocol> protocolFactory) {
        Thread listenerThread = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                System.out.println("Server listening on port " + port + "...");
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    Protocol protocol = protocolFactory.get();
                    ClientHandler handler = new ClientHandler(clientSocket, protocol, port);
                    new Thread(handler).start();
                }
            } catch (IOException e) {
                System.err.println("Could not listen on port: " + port + " (" + e.getMessage() + ")");
            }
        }, "Listener-" + port);

        listenerThread.start();
    }
}