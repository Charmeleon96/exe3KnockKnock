package exe3KnockKnock;

public interface Protocol {
    String processInput(String theInput);

    boolean isFinished();

    default boolean usesEndOfTurnMarker() {
        return false;
    }

    default boolean allowQuitCommand() {
        return false;
    }

    default void cleanup() { // if leaves early
        
    }
}