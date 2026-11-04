public class Semaphore {
    private int value;

    public Semaphore(int initialValue) 
    {
        this.value = initialValue;
    }

    public synchronized void acquire() throws InterruptedException 
    {
        while (value <= 0) {
            wait();
        }
        value--;
    }

    public synchronized boolean tryAcquire(long timeoutMs) throws InterruptedException 
    {
        long deadline = System.currentTimeMillis() + timeoutMs;
        long remaining = timeoutMs;
        while (value <= 0) {
            if (remaining <= 0) return false;
            wait(remaining);
            remaining = deadline - System.currentTimeMillis();
        }
        value--;
        return true;
    }

    public synchronized void release() 
    {
        value++;
        notifyAll();
    }
}