package Part3_RoboticArm;

// This is the low priority thread.
public class LoggerTask extends Thread {
    private final MotorController motor;

    public LoggerTask(MotorController motor) {
        super("Logger-Low");
        this.motor = motor;

        // Logger has the lowest priority in the system.
        setPriority(Thread.MIN_PRIORITY);
    }

    @Override
    public void run() {
        try {
            // Logger takes the shared motor for the same time in every mode.
            motor.enter("Logger", false);
            motor.useMotor("Logger", 300);

            // Logger releases the motor after finishing.
            motor.leave("Logger");
        } catch (InterruptedException e) {
            // I interrupt again so Java knows this thread was interrupted.
            interrupt();
        }
    }
}
