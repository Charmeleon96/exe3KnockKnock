package exe3KnockKnock;

public class RuppinRegistrationProtocol implements Protocol {
    private enum State {
        WAITING,
        ASK_REGISTER,
        REG_USERNAME,
        REG_PASSWORD,
        REG_STATUS,
        REG_YEARS,
        LOGIN_USERNAME,
        LOGIN_PASSWORD,
        ASK_UPDATE,
        ASK_CHANGE_USERNAME,
        UPDATE_USERNAME,
        ASK_CHANGE_PASSWORD,
        UPDATE_PASSWORD,
        ASK_CHANGE_YEARS,
        UPDATE_YEARS,
        DONE
    }

    private final ClientManager clientManager;
    private State state = State.WAITING;
    private boolean finished = false;

    // Temporary fields during registration
    private String pendingUsername;
    private String pendingPassword;
    private String pendingStatus;

    // Fields during login / update
    private String loginUsername;
    private Client loggedInClient;

    public RuppinRegistrationProtocol(ClientManager clientManager) {
        this.clientManager = clientManager;
    }

    @Override
    public String processInput(String theInput) {
        switch (state) {
            case WAITING:
                state = State.ASK_REGISTER;
                return "Do you want to register? (yes/no)";

            case ASK_REGISTER:
                if (theInput.equalsIgnoreCase("yes")) {
                    state = State.REG_USERNAME;
                    return "Enter a username:";
                } else if (theInput.equalsIgnoreCase("no")) {
                    state = State.LOGIN_USERNAME;
                    return "Username:";
                } else {
                    return "Please answer yes or no. Do you want to register? (yes/no)";
                }

            case REG_USERNAME:
                if (clientManager.reserveUsername(theInput)) {
                    pendingUsername = theInput;
                    state = State.REG_PASSWORD;
                    return "Checking name...\nOK. Enter a strong password:";
                } else {
                    return "Name not OK. Username exists. Choose a different name:";
                }

            case REG_PASSWORD:
                if (isStrongPassword(theInput)) {
                    pendingPassword = theInput;
                    state = State.REG_STATUS;
                    return "Password accepted.\nWhat is your academic status? (student/teacher/other)";
                } else {
                    return "Password not strong enough (min 9 chars, 1 uppercase, 1 lowercase, 1 digit). Try again:";
                }

            case REG_STATUS:
                pendingStatus = theInput;
                state = State.REG_YEARS;
                return "How many years have you been at Ruppin?";

            case REG_YEARS:
                int years;
                try {
                    years = Integer.parseInt(theInput.trim());
                    if (years < 0) {
                        return "Please enter a non-negative integer for years at Ruppin:";
                    }
                } catch (NumberFormatException e) {
                    return "Please enter a valid number for years at Ruppin:";
                }
                Client newClient = new Client(pendingUsername, pendingPassword, pendingStatus, years);
                clientManager.addClient(newClient);
                pendingUsername = null; // Reservation committed
                state = State.DONE;
                finished = true;
                return "Registration complete.";

            case LOGIN_USERNAME:
                loginUsername = theInput;
                state = State.LOGIN_PASSWORD;
                return "Password:";

            case LOGIN_PASSWORD:
                loggedInClient = clientManager.authenticate(loginUsername, theInput);
                if (loggedInClient == null) {
                    state = State.ASK_REGISTER;
                    return "Invalid username or password.\nDo you want to register? (yes/no)";
                }
                state = State.ASK_UPDATE;
                return "Welcome back, " + loggedInClient.getUsername() + ".\n"
                        + "Last time you defined yourself as " + loggedInClient.getAcademicStatus()
                        + " for " + loggedInClient.getYearsAtRuppin() + " years.\n"
                        + "Do you want to update your information? (yes/no)";

            case ASK_UPDATE:
                if (theInput.equalsIgnoreCase("no")) {
                    state = State.DONE;
                    finished = true;
                    return "Bye.";
                } else if (theInput.equalsIgnoreCase("yes")) {
                    state = State.ASK_CHANGE_USERNAME;
                    return "Do you want to change your username? (yes/no)";
                } else {
                    return "Please answer yes or no. Do you want to update your information? (yes/no)";
                }

            case ASK_CHANGE_USERNAME:
                if (theInput.equalsIgnoreCase("yes")) {
                    state = State.UPDATE_USERNAME;
                    return "Enter new username:";
                } else {
                    state = State.ASK_CHANGE_PASSWORD;
                    return "Do you want to change your password? (yes/no)";
                }

            case UPDATE_USERNAME:
                if (clientManager.updateUsername(loggedInClient, theInput)) {
                    state = State.ASK_CHANGE_PASSWORD;
                    return "Username updated successfully.\nDo you want to change your password? (yes/no)";
                } else {
                    return "Name not OK. Username exists. Choose a different name:";
                }

            case ASK_CHANGE_PASSWORD:
                if (theInput.equalsIgnoreCase("yes")) {
                    state = State.UPDATE_PASSWORD;
                    return "Enter new password:";
                } else {
                    state = State.ASK_CHANGE_YEARS;
                    return "Do you want to update your years of study? (yes/no)";
                }

            case UPDATE_PASSWORD:
                if (isStrongPassword(theInput)) {
                    clientManager.updatePassword(loggedInClient, theInput);
                    state = State.ASK_CHANGE_YEARS;
                    return "Password updated successfully.\nDo you want to update your years of study? (yes/no)";
                } else {
                    return "Password not strong enough (min 9 chars, 1 uppercase, 1 lowercase, 1 digit). Enter new password:";
                }

            case ASK_CHANGE_YEARS:
                if (theInput.equalsIgnoreCase("yes")) {
                    state = State.UPDATE_YEARS;
                    return "Enter number of years:";
                } else {
                    state = State.DONE;
                    finished = true;
                    return "Thanks. Your information has been updated.";
                }

            case UPDATE_YEARS:
                int updatedYears;
                try {
                    updatedYears = Integer.parseInt(theInput.trim());
                    if (updatedYears < 0) {
                        return "Please enter a non-negative integer:";
                    }
                } catch (NumberFormatException e) {
                    return "Please enter a valid number:";
                }
                clientManager.updateYears(loggedInClient, updatedYears);
                state = State.DONE;
                finished = true;
                return "Years of study updated successfully.\nThanks. Your information has been updated.";

            default:
                finished = true;
                return "Bye.";
        }
    }

    private boolean isStrongPassword(String password) {
        if (password == null || password.length() < 9) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isUpperCase(ch)) {
                hasUpper = true;
            } else if (Character.isLowerCase(ch)) {
                hasLower = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        return hasUpper && hasLower && hasDigit;
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public boolean usesEndOfTurnMarker() {
        return true;
    }

    @Override
    public void cleanup() {
        if (pendingUsername != null) {
            clientManager.releasePendingUsername(pendingUsername);
            pendingUsername = null;
        }
    }
}