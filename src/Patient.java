public class Patient extends Thread {
 
    private final int id;
    private final WaitingRoom waitingRoom;
 
    public Patient(int id, WaitingRoom waitingRoom) {
        super("P" + id);
        this.id = id;
        this.waitingRoom = waitingRoom;
    }
 
    /** Numeric id of the patient (1, 2, 3, ...). */
    public int getPatientId() {
        return id;
    }
 
    /** Display name of the patient: "P1", "P2", ... */
    public String getPatientName() {
        return "P" + id;
    }
 
     @Override
    public void run() {
        // Arrival is printed only here, so a patient sent back by a doctor doesn't "arrive" twice
        System.out.println(getPatientName() + " arrived.");

        // Blocks if the waiting room is full; WaitingRoom prints the entry messages
        waitingRoom.enter(this);
    }

    @Override
    public String toString() {
        return getPatientName();
    }
}