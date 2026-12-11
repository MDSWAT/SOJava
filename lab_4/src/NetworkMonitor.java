import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Lucrarea de laborator 4, varianta 13.
 * Monitorizeaza disponibilitatea retelei (ping catre 8.8.8.8). Daca conexiunea se pierde,
 * reporneste automat interfata de retea:
 *   Windows: netsh interface set interface name="..." admin=disabled / admin=enabled
 *   Linux:   nmcli networking off && nmcli networking on
 * Toate defectiunile se salveaza in jurnalul network_monitor.log, iar la prima rulare
 * programul se adauga singur la pornirea automata a sistemului.
 *
 * Compilare: javac NetworkMonitor.java
 * Rulare:    java NetworkMonitor [interval_secunde] [nume_interfata_Windows]
 */
public class NetworkMonitor {

    private static final String HOST = "8.8.8.8";
    private static final int FAILS_BEFORE_RESTART = 2;          // dupa cate ping-uri esuate repornim interfata
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final boolean WINDOWS = System.getProperty("os.name").toLowerCase().contains("win");
    private static final File HOME = new File(System.getProperty("user.home"));
    private static final File LOG = new File(HOME, "network_monitor.log");

    private static int intervalSec = 10;
    private static String winInterface = "Local Area Connection";   // Windows 7; pe Windows 10/11 de obicei "Ethernet"

    public static void main(String[] args) throws InterruptedException {
        if (args.length > 0) intervalSec = Integer.parseInt(args[0]);
        if (args.length > 1) winInterface = args[1];

        log("INFO", "Pornire monitor retea | sistem: " + System.getProperty("os.name")
                + " | tinta: " + HOST + " | interval: " + intervalSec + " s");
        addToAutostart();

        int fails = 0;
        boolean wasDown = false;
        LocalDateTime downSince = null;

        while (true) {
            boolean ok = ping(HOST);
            if (ok) {
                if (wasDown) {
                    long sec = java.time.Duration.between(downSince, LocalDateTime.now()).getSeconds();
                    log("OK", "Conexiunea a revenit dupa " + sec + " s");
                    wasDown = false;
                }
                fails = 0;
                System.out.println(now() + "  ping " + HOST + " OK");
            } else {
                fails++;
                if (!wasDown) { wasDown = true; downSince = LocalDateTime.now(); }
                log("EROARE", "Ping " + HOST + " esuat (" + fails + "/" + FAILS_BEFORE_RESTART + ")");
                if (fails >= FAILS_BEFORE_RESTART) {
                    restartInterface();
                    fails = 0;
                }
            }
            Thread.sleep(intervalSec * 1000L);
        }
    }

    /** Un singur ping cu timeout de 2 secunde; true daca gazda a raspuns. */
    static boolean ping(String host) {
        List<String> cmd = WINDOWS
                ? Arrays.asList("ping", "-n", "1", "-w", "2000", host)
                : Arrays.asList("ping", "-c", "1", "-W", "2", host);
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            readAll(p);
            return p.waitFor() == 0 && !(WINDOWS && lastOutput.contains("unreachable"));
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }

    /** Reporneste interfata de retea, cu comenzi diferite pentru Windows si Linux. */
    static void restartInterface() {
        log("ACTIUNE", "Conexiune pierduta - repornesc interfata de retea");
        List<List<String>> steps = new ArrayList<>();
        if (WINDOWS) {
            steps.add(Arrays.asList("netsh", "interface", "set", "interface", "name=" + winInterface, "admin=disabled"));
            steps.add(Arrays.asList("netsh", "interface", "set", "interface", "name=" + winInterface, "admin=enabled"));
        } else {
            steps.add(Arrays.asList("nmcli", "networking", "off"));
            steps.add(Arrays.asList("nmcli", "networking", "on"));
        }
        for (List<String> step : steps) {
            try {
                Process p = new ProcessBuilder(step).redirectErrorStream(true).start();
                readAll(p);
                int code = p.waitFor();
                log(code == 0 ? "ACTIUNE" : "EROARE", String.join(" ", step) + " -> cod " + code
                        + (lastOutput.trim().isEmpty() ? "" : " (" + lastOutput.trim() + ")"));
                Thread.sleep(3000);
            } catch (IOException | InterruptedException e) {
                log("EROARE", "Nu am putut rula: " + String.join(" ", step) + " - " + e.getMessage());
            }
        }
        // asteptam ca DHCP sa primeasca din nou o adresa
        try { Thread.sleep(8000); } catch (InterruptedException ignored) { }
    }

    /** Adauga programul la pornirea automata: registrul Run in Windows, fisier .desktop in Linux. */
    static void addToAutostart() {
        String dir = new File(".").toPath().toAbsolutePath().normalize().toString();
        String java = new File(System.getProperty("java.home"), "bin" + File.separator + (WINDOWS ? "javaw.exe" : "java")).getPath();
        try {
            if (WINDOWS) {
                String value = "\"" + java + "\" -cp \"" + dir + "\" NetworkMonitor";
                Process p = new ProcessBuilder("reg", "add", "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run",
                        "/v", "NetworkMonitor", "/t", "REG_SZ", "/d", value, "/f").redirectErrorStream(true).start();
                readAll(p);
                log("INFO", "Autostart (registru Run): " + (p.waitFor() == 0 ? "adaugat" : "eroare"));
            } else {
                File autostart = new File(HOME, ".config/autostart");
                autostart.mkdirs();
                File desktop = new File(autostart, "NetworkMonitor.desktop");
                try (PrintWriter w = new PrintWriter(new FileWriter(desktop))) {
                    w.println("[Desktop Entry]");
                    w.println("Type=Application");
                    w.println("Name=Network Monitor");
                    w.println("Comment=Monitorizarea retelei (Lab 4, varianta 13)");
                    w.println("Exec=sh -c 'cd " + dir + " && " + java + " NetworkMonitor'");
                    w.println("X-GNOME-Autostart-enabled=true");
                }
                log("INFO", "Autostart (Linux): " + desktop.getPath());
            }
        } catch (IOException | InterruptedException e) {
            log("EROARE", "Autostart esuat: " + e.getMessage());
        }
    }

    // ---------- utilitare ----------
    private static String lastOutput = "";

    private static void readAll(Process p) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
        }
        lastOutput = sb.toString();
    }

    private static String now() { return LocalDateTime.now().format(TS); }

    /** Scrie in consola si adauga in jurnal. */
    static synchronized void log(String level, String msg) {
        String line = now() + " [" + level + "] " + msg;
        System.out.println(line);
        try (FileWriter w = new FileWriter(LOG, true)) {
            w.write(line + System.lineSeparator());
        } catch (IOException e) {
            System.out.println("Nu pot scrie in jurnal: " + e.getMessage());
        }
    }
}
