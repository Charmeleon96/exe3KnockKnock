package exe3KnockKnock;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;
    private final Protocol protocol;
    private final int port;

    public ClientHandler(Socket clientSocket, Protocol protocol, int port) {
        this.clientSocket = clientSocket;
        this.protocol = protocol;
        this.port = port;
    }

    @Override
    public void run() {
        String tag = "[Port " + port + " | " + Thread.currentThread().getName() + "]";
        System.out.println(tag + " Client connected from " + clientSocket.getRemoteSocketAddress());

        try (
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))
        ) {
            String outputLine = protocol.processInput(null);
            sendOutput(out, outputLine, tag);

            String inputLine;
            while (!protocol.isFinished() && (inputLine = in.readLine()) != null) {
                System.out.println(tag + " Client: " + inputLine);
                if (protocol.allowQuitCommand() && inputLine.equals("q")) {
                    break;
                }
                outputLine = protocol.processInput(inputLine);
                sendOutput(out, outputLine, tag);
            }
        } catch (IOException e) {
            System.err.println(tag + " Connection error: " + e.getMessage());
        } finally {
            protocol.cleanup();
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.err.println(tag + " Failed to close socket: " + e.getMessage());
            }
            System.out.println(tag + " Client disconnected.");
        }
    }

    private void sendOutput(PrintWriter out, String outputLine, String tag) {
        if (outputLine == null) {
            return;
        }
        String[] lines = outputLine.split("\n");
        for (String line : lines) {
            System.out.println(tag + " Server: " + line);
            out.println(line);
        }
        // empty line marks end of server's turn when the conversation continues
        if (protocol.usesEndOfTurnMarker() && !protocol.isFinished()) {
            out.println("");
        }
    }
}