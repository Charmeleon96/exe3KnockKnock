package exe3KnockKnock;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ClientManager {
    private final List<Client> clientState = new ArrayList<>();
    private final Set<String> pendingUsernames = new HashSet<>();
    private int backupCounter = 0;

    public synchronized boolean usernameExists(String username) {
        return clientState.contains(new Client(username)) || pendingUsernames.contains(username);
    }

    // Atomically checks availability and reserves the username during registration
    public synchronized boolean reserveUsername(String username) {
        if (usernameExists(username)) {
            return false;
        }
        pendingUsernames.add(username);
        return true;
    }

    //releases if disconected before signing up
    public synchronized void releasePendingUsername(String username) {
        if (username != null) {
            pendingUsernames.remove(username);
        }
    }

    // triggers csv backup every 3rd signiup
    public synchronized void addClient(Client newClient) {
        pendingUsernames.remove(newClient.getUsername());
        if (!clientState.contains(newClient)) {
            clientState.add(newClient);
            System.out.println("[ClientManager] Added " + newClient + ". Total clients: " + clientState.size());
            if (clientState.size() % 3 == 0) {
                backupToCsv();
            }
        }
    }

    public synchronized Client authenticate(String username, String password) {
        int index = clientState.indexOf(new Client(username));
        if (index != -1) {
            Client existing = clientState.get(index);
            if (existing.getPassword().equals(password)) {
                return existing;
            }
        }
        return null;
    }

    public synchronized boolean updateUsername(Client client, String newUsername) {
        if (usernameExists(newUsername)) {
            return false;
        }
        client.setUsername(newUsername);
        return true;
    }

    public synchronized void updatePassword(Client client, String newPassword) {
        client.setPassword(newPassword);
    }

    public synchronized void updateYears(Client client, int newYears) {
        client.setYearsAtRuppin(newYears);
    }

    public synchronized int getClientCount() {
        return clientState.size();
    }

    private void backupToCsv() {
        backupCounter++;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss_SSS");
        String timestamp = LocalDateTime.now().format(formatter);
        String fileName = "backup_" + timestamp + "_" + backupCounter + ".csv";

        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("username,password,academicStatus,yearsAtRuppin");
            for (Client c : clientState) {
                writer.println(c.toCsvRow());
            }
            System.out.println("[Backup] Saved CSV backup: " + fileName + " (" + clientState.size() + " clients)");
        } catch (IOException e) {
            System.err.println("[Backup] Failed to write CSV backup " + fileName + ": " + e.getMessage());
        }
    }
}