package Part3_RoboticArm;

import java.util.ArrayList;
import java.util.List;

/**
 * One simulated processor shared by the three tasks.
 * Work is done in 10 ms steps. Before each step, the ready task with the highest
 * priority gets the processor, so a higher-priority task can interrupt a lower one.
 * Java does not promise this for real threads, which is why it is simulated here.
 */
public class Cpu {
    private static final int STEP_MS = 10;

    private final List<Thread> ready = new ArrayList<Thread>();
    private boolean busy = false;

    /** Uses the processor for timeMs in total, not counting time spent interrupted. */
    public void work(int timeMs) throws InterruptedException {
        Thread me = Thread.currentThread();

        synchronized (this) {
            ready.add(me);
        }

        try {
            for (int done = 0; done < timeMs; done += STEP_MS) {
                synchronized (this) {
                    // Wait until the processor is free and this is the most urgent task.
                    while (busy || mostUrgent() != me) {
                        wait();
                    }
                    busy = true;
                }

                try {
                    Thread.sleep(STEP_MS);
                } finally {
                    synchronized (this) {
                        busy = false;
                        notifyAll();
                    }
                }
            }
        } finally {
            synchronized (this) {
                ready.remove(me);
                notifyAll();
            }
        }
    }

    private Thread mostUrgent() {
        Thread best = null;
        for (Thread task : ready) {
            if (best == null || task.getPriority() > best.getPriority()) {
                best = task;
            }
        }
        return best;
    }
}
