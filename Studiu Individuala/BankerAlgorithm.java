import java.util.ArrayList;
import java.util.List;

public class BankerAlgorithm {
    private static final long USE_TIME_MILLIS = 10;

    public static void main(String[] args) throws InterruptedException {
        runScenario(
                "STARE SIGURĂ",
                SafeStateData.createAllocation(),
                SafeStateData.createMaximum(),
                SafeStateData.createTotalResources()
        );

        runScenario(
                "STARE NESIGURĂ",
                UnsafeStateData.createAllocation(),
                UnsafeStateData.createMaximum(),
                UnsafeStateData.createTotalResources()
        );
    }

    private static void runScenario(
            String name,
            int[][] allocation,
            int[][] maximum,
            int[] totalResources) throws InterruptedException {

        List<Integer> sequence =
                findSafeSequence(allocation, maximum, totalResources);

        System.out.println("\n--- " + name + " ---");
        System.out.println("Procese: " + allocation.length);
        System.out.println("Tipuri de resurse: " + totalResources.length);

        if (sequence == null) {
            System.out.println("Rezultat: sistemul este nesigur.");
            System.out.println("Nu s-a găsit o secvență sigură.");
            return;
        }

        System.out.println("Rezultat: sistemul este sigur.");
        System.out.println("Secvență sigură: " + formatSequence(sequence));

        ResourceSynchronizer synchronizer =
                new ResourceSynchronizer(allocation, maximum, totalResources);

        List<ProcessThread> threads = new ArrayList<>();

        for (int position = 0; position < sequence.size(); position++) {
            int processId = sequence.get(position);
            threads.add(new ProcessThread(
                    processId, position, USE_TIME_MILLIS, synchronizer
            ));
        }

        for (ProcessThread thread : threads) {
            thread.start();
        }

        for (ProcessThread thread : threads) {
            thread.join();
        }

        System.out.println("Simularea firelor s-a încheiat.");
    }

    private static List<Integer> findSafeSequence(
            int[][] allocation,
            int[][] maximum,
            int[] totalResources) {

        int processCount = allocation.length;
        int resourceCount = totalResources.length;
        int[] available = totalResources.clone();
        int[][] need = new int[processCount][resourceCount];

        for (int i = 0; i < processCount; i++) {
            for (int j = 0; j < resourceCount; j++) {
                available[j] -= allocation[i][j];
                need[i][j] = maximum[i][j] - allocation[i][j];

                if (available[j] < 0 || need[i][j] < 0) {
                    return null;
                }
            }
        }

        boolean[] finished = new boolean[processCount];
        List<Integer> sequence = new ArrayList<>();

        while (sequence.size() < processCount) {
            boolean progress = false;

            for (int i = 0; i < processCount; i++) {
                if (finished[i]) {
                    continue;
                }

                boolean canFinish = true;
                for (int j = 0; j < resourceCount; j++) {
                    if (need[i][j] > available[j]) {
                        canFinish = false;
                        break;
                    }
                }

                if (canFinish) {
                    for (int j = 0; j < resourceCount; j++) {
                        available[j] += allocation[i][j];
                    }

                    finished[i] = true;
                    sequence.add(i);
                    progress = true;
                }
            }

            if (!progress) {
                return null;
            }
        }

        return sequence;
    }

    private static String formatSequence(List<Integer> sequence) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < sequence.size(); i++) {
            if (i > 0) {
                result.append(" -> ");
            }
            result.append("P").append(sequence.get(i));
        }

        return result.toString();
    }
}
