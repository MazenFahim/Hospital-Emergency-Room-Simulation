public class WaitingRoom {
    private final Patient[] buffer;
    private int in = 0, out = 0, count = 0;
    private int completed = 0;
    private final int totalPatients;

    private final Semaphore mutex = new Semaphore(1);  
    private final Semaphore emptySlots;                
    private final Semaphore fullSlots = new Semaphore(0); 

    public WaitingRoom(int capacity, int totalPatients) {
        this.buffer = new Patient[capacity];
        this.totalPatients = totalPatients;
        this.emptySlots = new Semaphore(capacity);
    }

  
    private void acquire(Semaphore s) {
        boolean interrupted = false;
        while (true) {
            try {
                s.acquire();
                break;
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        if (interrupted) Thread.currentThread().interrupt();
    }

    private boolean tryNow(Semaphore s) {
        try {
            return s.tryAcquire(0);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public void enter(Patient patient) {
        if (patient == null) return;

        if (!tryNow(emptySlots)) {               
            System.out.println("The waiting room is full." + System.lineSeparator()
                    + patient.getName() + " is waiting outside for an available seat.");
            acquire(emptySlots);                   
        }

        acquire(mutex);                            
        buffer[in] = patient;
        in = (in + 1) % buffer.length;
        count++;
        System.out.println(patient.getName() + " entered the waiting room.");
        mutex.release();
        fullSlots.release();                    
    }

   
    public Patient getPatient(int doctorId) {
        acquire(fullSlots);                        
        acquire(mutex);

        if (count == 0) {                          
            mutex.release();
            fullSlots.release();                  
            return null;
        }

        Patient p = buffer[out];
        buffer[out] = null;
        out = (out + 1) % buffer.length;
        count--;
        System.out.println("Doctor " + doctorId + " is assigned to " + p.getName() + ".");
        mutex.release();
        emptySlots.release();                      
        return p;
    }


    public boolean markPatientTreated() {
        acquire(mutex);
        completed++;
        boolean allDone = (completed == totalPatients);
        mutex.release();

        if (allDone) fullSlots.release();         
        return allDone;
    }

    public boolean areAllPatientsTreated() {
        acquire(mutex);
        boolean done = (completed == totalPatients);
        mutex.release();
        return done;
    }
}