import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;

public class SystemMonitor {
    public static void main(String[] args) throws InterruptedException {
        OperatingSystemMXBean os =
                ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);

        while (true) {
            double cpu = os.getSystemCpuLoad() * 100;
            long ramLibera = os.getFreeMemorySize() / (1024 * 1024);

            System.out.printf(
                    "CPU: %.1f%% | RAM liberă: %d MB%n",
                    cpu,
                    ramLibera
            );

            Thread.sleep(5000);
        }
    }
}
