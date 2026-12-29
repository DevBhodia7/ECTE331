package Part3_RoboticArm;

// This is the medium priority thread.
public class MotionPlannerTask extends Thread {
    private final MotorController motor;
    private final Cpu cpu;

    public MotionPlannerTask(MotorController motor, Cpu cpu) {
        super("MotionPlanner-Medium");
        this.motor = motor;
        this.cpu = cpu;

        // Motion Planner has medium priority.
        setPriority(Thread.NORM_PRIORITY);
    }

    @Override
    public void run() {
        try {
            // Planning only needs the processor, not the motor.
            // With no protection it interrupts Logger, which still holds the motor,
            // so Safety Monitor has to wait for this work as well.
            MotorController.print("Motion Planner is ready to plan the next move");
            cpu.work(250);
            MotorController.print("Motion Planner finished planning");

            // Motion Planner also needs the shared motor.
            motor.enter("Motion Planner", false);

            // This simulates sending movement commands to the motor.
            motor.useMotor("Motion Planner", 100);

            // Motion Planner releases the motor.
            motor.leave("Motion Planner");
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
