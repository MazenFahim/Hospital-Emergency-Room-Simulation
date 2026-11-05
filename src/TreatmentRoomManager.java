public class TreatmentRoomManager {
    private final Semaphore rooms = new Semaphore(2);

    public boolean acquire(int doctorId, long timeoutMs) {
        System.out.println("Doctor " + doctorId + " is trying to acquire a treatment room.");
        try {
            if (rooms.tryAcquire(timeoutMs)) {
                System.out.println("Doctor " + doctorId + " acquired a treatment room.");
                return true;
            }
            System.out.println("Doctor " + doctorId + " could not acquire a treatment room.");
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public void releaseRoom(int doctorId) {
        rooms.release();
        System.out.println("Doctor " + doctorId + " released the treatment room.");
    }
}
