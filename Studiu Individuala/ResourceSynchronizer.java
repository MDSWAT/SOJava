public class ResourceSynchronizer {
    private final int[][] allocation;
    private final int[][] need;
    private final int[] available;
    private int nextPosition = 0;

    public ResourceSynchronizer(
            int[][] allocation,
            int[][] maximum,
            int[] totalResources) {

        this.allocation = allocation;
        int processCount = allocation.length;
        int resourceCount = totalResources.length;

        this.need = new int[processCount][resourceCount];
        this.available = totalResources.clone();

        for (int i = 0; i < processCount; i++) {
            for (int j = 0; j < resourceCount; j++) {
                this.need[i][j] = maximum[i][j] - allocation[i][j];
                this.available[j] -= allocation[i][j];
            }
        }
    }

    public synchronized void executeProcess(
            int processId,
            int orderPosition,
            long useTimeMillis) throws InterruptedException {

        while (orderPosition != nextPosition) {
            wait();
        }

        for (int j = 0; j < available.length; j++) {
            if (need[processId][j] > available[j]) {
                throw new IllegalStateException(
                        "Resurse insuficiente pentru P" + processId);
            }
        }

        for (int j = 0; j < available.length; j++) {
            available[j] -= need[processId][j];
        }

        System.out.println("P" + processId + " a primit resursele.");

        Thread.sleep(useTimeMillis);

        for (int j = 0; j < available.length; j++) {
            available[j] += need[processId][j] + allocation[processId][j];
        }

        System.out.println("P" + processId + " a terminat și a eliberat resursele.");

        nextPosition++;
        notifyAll();
    }
}
