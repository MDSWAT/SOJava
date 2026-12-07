import java.util.Arrays;

public class UnsafeStateData {
    public static final int PROCESS_COUNT = 235;
    public static final int RESOURCE_COUNT = 238;

    public static int[][] createAllocation() {
        int[][] allocation =
                new int[PROCESS_COUNT][RESOURCE_COUNT];

        for (int[] row : allocation) {
            Arrays.fill(row, 1);
        }

        return allocation;
    }

    public static int[][] createMaximum() {
        int[][] maximum =
                new int[PROCESS_COUNT][RESOURCE_COUNT];

        for (int[] row : maximum) {
            Arrays.fill(row, 2);
        }

        return maximum;
    }

    public static int[] createTotalResources() {
        int[] total = new int[RESOURCE_COUNT];
        Arrays.fill(total, 235);
        return total;
    }
}
