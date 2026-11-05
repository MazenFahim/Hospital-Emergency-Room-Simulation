public class TreatmentRoomManager {
    private final Semaphore rooms = new Semaphore(2);

    public boolean acquireRoom(long timeoutMs) {
        try {
            return rooms.tryAcquire(timeoutMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public void releaseRoom() {
        rooms.release();
    }
}
