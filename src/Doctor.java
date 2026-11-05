public class Doctor extends Thread {
    private final int doctorID;
    private final WaitingRoom waitingRoom;
    private final TreatmentRoomManager treatmentRoomManager;
    private static final long ROOM_TIMEOUT = 3000; // 3 Seconds

    public Doctor(int doctorID,
                  WaitingRoom waitingRoom,
                  TreatmentRoomManager treatmentRoomManager) {
        this.doctorID = doctorID;
        this.waitingRoom = waitingRoom;
        this.treatmentRoomManager = treatmentRoomManager;
    }

    private Patient pickPatient() {
        return waitingRoom.getPatient(doctorID);
    }

    private void releaseTreatmentRoom(int doctorId) {
        treatmentRoomManager.releaseRoom(doctorId);
    }

    private void sendPatientBackToWaitingRoom(Patient patient) {
        waitingRoom.enter(patient);
    }

    private void logTryingToAcquireRoom() {
        System.out.println("Doctor " + doctorID + " is trying to acquire a treatment room.");
    }

    private void logAcquiredTreatmentRoom() {
        System.out.println("Doctor " + doctorID + " acquired a treatment room.");
    }

    private void logCouldNotAcquireRoom() {
        System.out.println("Doctor " + doctorID + " could not acquire a treatment room.");
    }

    private void logBeginTreatment(Patient patient) {
        System.out.println("Doctor " + doctorID + " begins treating " + patient.getName() + ".");
    }

    private void logFinishTreatment(Patient patient) {
        System.out.println("Doctor " + doctorID + " finished treating " + patient.getName() + ".");
    }

    private void logReleasedTreatmentRoom() {
        System.out.println("Doctor " + doctorID + " released the treatment room.");
    }

    private void logSendingPatientBack(Patient patient) {
        System.out.println("Doctor " + doctorID + " is sending " + patient.getName() + " back to the waiting room.");
    }

    private void logDoctorIsAvailable() {
        System.out.println("Doctor " + doctorID + " is now available.");
    }

    private void logPatientLeft(Patient patient) {
        System.out.println(patient.getName() + " left.");
    }

    @Override
    public void run() {
        while (!waitingRoom.areAllPatientsTreated()) {
            Patient patient = pickPatient();
            if (patient == null) {
                break; // no patient in waiting room, kill doctor
            }
            logTryingToAcquireRoom();
            boolean gotRoom = treatmentRoomManager.acquire(doctorID, ROOM_TIMEOUT);
            if (gotRoom) {
                // acquire room and log
                logAcquiredTreatmentRoom();
                logBeginTreatment(patient);
                // random simulation, mocking real treatment
                try {
                    long treatmentTime = (long) (Math.random() * 3000) + 1000;
                    Thread.sleep(treatmentTime);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                // treatment done, log and release room
                logFinishTreatment(patient);
                releaseTreatmentRoom(doctorID);
                logReleasedTreatmentRoom();
                // doctor available again after treatment
                logDoctorIsAvailable();
                logPatientLeft(patient);
                waitingRoom.markPatientTreated();
            } else {
                // no room available, send patient back to Waiting Room
                logCouldNotAcquireRoom();
                logSendingPatientBack(patient);
                sendPatientBackToWaitingRoom(patient);
                // free doctor for a new patient.
                logDoctorIsAvailable();
            }
        }
    }
}