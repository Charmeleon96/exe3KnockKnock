package exe3KnockKnock;

import java.util.Objects;

public class Client {
    private String username;
    private String password;
    private String academicStatus;
    private int yearsAtRuppin;

    public Client(String username, String password, String academicStatus, int yearsAtRuppin) {
        this.username = username;
        this.password = password;
        this.academicStatus = academicStatus;
        this.yearsAtRuppin = yearsAtRuppin;
    }

    // look username
    public Client(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAcademicStatus() {
        return academicStatus;
    }

    public void setAcademicStatus(String academicStatus) {
        this.academicStatus = academicStatus;
    }

    public int getYearsAtRuppin() {
        return yearsAtRuppin;
    }

    public void setYearsAtRuppin(int yearsAtRuppin) {
        this.yearsAtRuppin = yearsAtRuppin;
    }

    public String toCsvRow() {
        return username + "," + password + "," + academicStatus + "," + yearsAtRuppin;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Client)) {
            return false;
        }
        Client other = (Client) obj;
        // Case-sensitive
        return Objects.equals(this.username, other.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    @Override
    public String toString() {
        return "Client{username='" + username + "', status='" + academicStatus
                + "', years=" + yearsAtRuppin + "}";
    }
}