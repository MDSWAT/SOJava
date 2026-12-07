public class ProcessThread extends Thread {
    private final int processId;
    private final int orderPosition;
    private final long useTimeMillis;
    private final ResourceSynchronizer synchronizer;

    public ProcessThread(
            int processId,
            int orderPosition,
            long useTimeMillis,
            ResourceSynchronizer synchronizer) {

        super("P" + processId);
        this.processId = processId;
        this.orderPosition = orderPosition;
        this.useTimeMillis = useTimeMillis;
        this.synchronizer = synchronizer;
    }

    @Override
    public void run() {
        try {
            synchronizer.executeProcess(
                    processId,
                    orderPosition,
                    useTimeMillis
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(getName() + " a fost întrerupt.");
        }
    }
}
