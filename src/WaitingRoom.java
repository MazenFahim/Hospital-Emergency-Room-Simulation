public class WaitingRoom {
    private final Patient[] buffer;
    private int in = 0;
    private int out = 0;
    private int count = 0;
    private int completed = 0;
    private final int totalPatients;

    private final Semaphore mutex = new Semaphore(1);
    private final Semaphore emptySlots;
    private final Semaphore fullSlots = new Semaphore(0);

    public WaitingRoom(int capacity, int totalPatients) {
        this.totalPatients = totalPatients;
        this.buffer = new Patient[capacity];
        this.emptySlots = new Semaphore(capacity);
    }

    private void acquire(Semaphore s) {
        try {
            s.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void enter(Patient patient) {
        boolean acquiredImmediate = false;
        try {
            acquiredImmediate = emptySlots.tryAcquire(0);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        if (!acquiredImmediate) {
            System.out.println("The waiting room is full.\n"
                    + patient.getPatientName() + " is waiting outside for an available seat.");
            acquire(emptySlots);
        }

        acquire(mutex);
        buffer[in] = patient;
        in = (in + 1) % buffer.length;
        count++;
        System.out.println(patient.getPatientName() + " entered the waiting room.");
        mutex.release();
        fullSlots.release();
    }

    public Patient getPatient(int doctorId) {
        acquire(fullSlots);
        acquire(mutex);

        if (count == 0 && completed == totalPatients) {
            mutex.release();
            fullSlots.release();
            return null;
        }

        Patient patient = buffer[out];
        buffer[out] = null;
        out = (out + 1) % buffer.length;
        count--;
        System.out.println("Doctor " + doctorId + " is assigned to " + patient.getPatientName() + ".");
        mutex.release();
        emptySlots.release();
        return patient;
    }

    public boolean markPatientTreated() {
        acquire(mutex);
        completed++;
        boolean allDone = (completed == totalPatients);
        mutex.release();

        if (allDone) {
            fullSlots.release();
        }
        return allDone;
    }

    public boolean areAllPatientsTreated() {
        acquire(mutex);
        boolean done = (completed == totalPatients);
        mutex.release();
        return done;
    }
}
