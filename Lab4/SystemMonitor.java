import com.sun.management.OperatingSystemMXBean;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

public class SystemMonitor {

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("--install-startup")) {
            installStartup();
            return;
        }

        if (args.length > 0) {
            System.out.println("Argument necunoscut.");
            return;
        }

        OperatingSystemMXBean os =
                ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);

        if (os == null) {
            System.out.println("OperatingSystemMXBean nu este disponibil.");
            return;
        }

        while (true) {
            double cpuLoad = os.getSystemCpuLoad();
            String cpuText = cpuLoad < 0
                    ? "indisponibil"
                    : String.format(Locale.ROOT, "%.1f%%", cpuLoad * 100);

            long ramLibera = os.getFreeMemorySize() / (1024 * 1024);
            long ramTotala = os.getTotalMemorySize() / (1024 * 1024);

            System.out.printf(
                    "CPU: %s | RAM liberă: %d MB / %d MB%n",
                    cpuText,
                    ramLibera,
                    ramTotala
            );

            Thread.sleep(5000);
        }
    }

    private static void installStartup() throws Exception {
        Path classLocation = Paths.get(
                SystemMonitor.class.getProtectionDomain()
                        .getCodeSource().getLocation().toURI()
        ).toAbsolutePath();

        String java = Paths.get(
                System.getProperty("java.home"),
                "bin",
                "java.exe"
        ).toString();

        String command = "\"" + java + "\" -cp \""
                + classLocation + "\" SystemMonitor";

        Process process = new ProcessBuilder(
                "reg",
                "add",
                "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run",
                "/v", "SystemMonitor",
                "/t", "REG_SZ",
                "/d", command,
                "/f"
        ).inheritIO().start();

        int result = process.waitFor();

        if (result != 0) {
            throw new IOException("Nu s-a putut configura pornirea automată.");
        }

        System.out.println("Pornirea automată a fost configurată.");
    }
}
