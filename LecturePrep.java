class MathTask implements Runnable{
    private int id;

    public MathTask(int id) {
        this.id = id;
    }

    @Override
    public void run() {
        long sum = 0;
        System.out.println("Thread " + id + " is starting...");

        for(int j = 0; j < 10_000_000; j++) {
            sum += id * j + Math.pow(id, 3);
        }

        System.out.println("Thread " + id + " is done. Result: " + sum);
    }
}

class Counter {
    private int count = 0;
    private boolean bChanged = false;

    public synchronized void increment() {
        while(bChanged) {
            try {
                wait();
            } catch (Exception e) {
                
            }
        }

        int temp = count;
        temp = temp + 1;
        count = temp;
        System.out.println("Increment: " + count);
        bChanged = true;
        notify();
    }

    public synchronized int getCount() {
        while(!bChanged) {
            try {
                wait();
            } catch (Exception e) {
                
            }
        }
        System.out.println("Get: " + count);
        bChanged = false;
        notify();
        return count;
    }
}

class IncrementThread extends Thread {
    private Counter counter;

    public IncrementThread(Counter c) {
        this.counter = c;
    }

    @Override
    public void run() {
        for(int i = 0; i < 4; i++) {
            counter.increment();
        }
    }
}

class CounterThread extends Thread {
    private Counter counter;

    public CounterThread(Counter c) {
        this.counter = c;
    }

    @Override
    public void run() {
        for(int i = 0; i < 4; i++) {
            counter.getCount();
        }
    }
}

class MutualOperations {
    Object lock1 = new Object();
    Object lock2 = new Object();

    public void methodA() {
        synchronized(lock1) {
            System.out.println(Thread.currentThread().getName() + ": Holding lock 1...");
            try {
                Thread.sleep(50);
            } catch (Exception e) {
            }

            System.out.println(Thread.currentThread().getName() + ": Waiting for lock 2...");
            synchronized(lock2) {
                System.out.println("MethodA finished");
            }
        }
    }

    public void methodB() {
        synchronized(lock1) {
            System.out.println(Thread.currentThread().getName() + ": Holding lock 2...");
            try {
                Thread.sleep(50);
            } catch (Exception e) {
            }

            System.out.println(Thread.currentThread().getName() + ": Waiting for lock 1...");
            synchronized(lock2) {
                System.out.println("MethodB finished");
            }
        }
    }
}

public class LecturePrep {
    public static void main(String[] args) {
        ParallelLoop();
    }

    public static void CheckRace() throws InterruptedException {
        Counter sharedCounter = new Counter();

        Thread t1 = new IncrementThread(sharedCounter);
        Thread t2 = new IncrementThread(sharedCounter);
        Thread t3 = new IncrementThread(sharedCounter);
        Thread t4 = new IncrementThread(sharedCounter);

        t1.start(); t2.start(); t3.start(); t4.start();
        t1.join(); t2.join(); t3.join(); t4.join();

        System.out.println("Actual: " + sharedCounter.getCount());
    }

    public static void CheckRaceWait() {
        Counter sharedCounter = new Counter();

        Thread t1 = new IncrementThread(sharedCounter);
        Thread t2 = new CounterThread(sharedCounter);

        t1.start();
        t2.start();
    }

    public static void ParallelLoop() {
        int coreCount = Runtime.getRuntime().availableProcessors();

        Thread[] single = new Thread[1];
        long start1 = System.currentTimeMillis();
        single[0] = new Thread(new MathTask(1));
        single[0].start();
        try { single[0].join(); } catch (InterruptedException e) {}
        long end1 = System.currentTimeMillis();
        System.out.println("1 thread time:  " + (end1 - start1) + "ms");

        Thread[] threads = new Thread[coreCount];
        long startTime = System.currentTimeMillis();

        for(int i = 1; i <= coreCount; i++) {
            MathTask task = new MathTask(i);
            threads[i-1] = new Thread(task);

            threads[i-1].start();
        }

        try {
            for(int i = 0; i < threads.length; i++) {
                threads[i].join();
            }
        } catch (InterruptedException e) {
            System.out.println("Interruption in main thread");
        }

        long endTime = System.currentTimeMillis();

        System.out.println("Total parallel time: " + (endTime - startTime) + "ms");
        //System.out.println("Main thread is finished spawning workers!");
    }

    public static void SequentialLoop() {
        long[] sum = new long[4];

        long startTime = System.currentTimeMillis();

        for(int i = 1; i <= 4; i++) {
            System.out.println("Starting loop " + i);
            for(int j = 0; j < 10_000_000; j++) {
                sum[i-1] += i * j + Math.pow(i, 3);
            }
        }

        long endTime = System.currentTimeMillis();

        System.out.println("Total time: " + (endTime - startTime) + "ms");
        System.out.println("Final result: " + (sum[0] + sum[1] + sum[2] + sum[3]));
    }

    public static void DeadLock() {
        MutualOperations ops = new MutualOperations();
        new Thread(() -> {ops.methodA();}, "Thread-A").start();
        new Thread(() -> {ops.methodB();}, "Thread-B").start();

    }
}
class SharedResource{
    int value;
    boolean bChanged;

    public synchronized void set(int v) {
        while (bChanged) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        this.value = v;
        System.out.println("Producer set: " + value);
        bChanged = true;
        notify();
    }

    public synchronized int get() {
        while (!bChanged) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("Consumer got: " + value);
        bChanged = false;
        notify();
        return value;
    }
}
