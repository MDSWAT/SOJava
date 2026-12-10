import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ComenziParalele {

    public static void main(String[] args) {
        String adresa = "8.8.8.8";
        Path fisierPing = Path.of("rezultat_ping.txt");
        Path fisierTracert = Path.of("rezultat_tracert.txt");

        try {
            // Pregatim comenzile Windows.
            ProcessBuilder ping = new ProcessBuilder("ping", "-n", "4", adresa);
            ping.redirectErrorStream(true);

            ProcessBuilder tracert = new ProcessBuilder(
                    "tracert", "-d", "-h", "10", "-w", "500", adresa
            );
            tracert.redirectErrorStream(true);

            // Pornim ambele comenzi inainte sa asteptam rezultatele.
            Process procesPing = ping.start();
            Process procesTracert = tracert.start();
            System.out.println("Comenzile ping si tracert au fost pornite.");

            // Firul suplimentar citeste rezultatele de la ping.
            Thread firPing = new Thread(() ->
                    afiseazaSiSalveaza(procesPing, "PING", fisierPing));
            firPing.start();

            // In acelasi timp, firul principal citeste rezultatele de la tracert.
            afiseazaSiSalveaza(procesTracert, "TRACERT", fisierTracert);

            int codPing = procesPing.waitFor();
            int codTracert = procesTracert.waitFor();
            firPing.join();

            System.out.println("\nCod de terminare PING: " + codPing);
            System.out.println("Cod de terminare TRACERT: " + codTracert);

        } catch (IOException e) {
            System.err.println("Eroare la pornirea comenzilor: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Asteptarea a fost intrerupta.");
        }
    }

    private static void afiseazaSiSalveaza(Process proces, String nume, Path fisier) {
        try (
                BufferedReader cititor = proces.inputReader();
                BufferedWriter scriitor = Files.newBufferedWriter(fisier)
        ) {
            String linie;

            while ((linie = cititor.readLine()) != null) {
                System.out.println(nume + ": " + linie);

                scriitor.write(linie);
                scriitor.newLine();
                scriitor.flush();
            }
        } catch (IOException e) {
            System.err.println("Eroare la citire sau scriere pentru "
                    + nume + ": " + e.getMessage());
        }
    }
}