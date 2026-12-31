package exe3KnockKnock;

import java.io.*;
import java.net.*;

public class RuppinClient {
    public static void main(String[] args) throws IOException {
        Socket socket = null;
        PrintWriter out = null;
        BufferedReader in = null;

        try {
            socket = new Socket("127.0.0.1", 4445);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (UnknownHostException e) {
            System.err.println("Don't know about host: 127.0.0.1.");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Couldn't get I/O for the connection to: 127.0.0.1.");
            System.exit(1);
        }

        BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            boolean serverClosed = false;
            String fromServer;

            // read until empty turn
            while (true) {
                fromServer = in.readLine();
                if (fromServer == null) {
                    serverClosed = true;
                    break;
                }
                if (fromServer.isEmpty()) {
                    break;
                }
                System.out.println("Server: " + fromServer);
            }

            if (serverClosed) {
                break;
            }

            String fromUser = stdIn.readLine();
            if (fromUser == null) {
                break;
            }
            System.out.println("Client: " + fromUser);
            out.println(fromUser);
        }

        out.close();
        in.close();
        stdIn.close();
        socket.close();
    }
}