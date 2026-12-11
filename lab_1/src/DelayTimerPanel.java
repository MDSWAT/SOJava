import javax.swing.*;
import java.awt.*;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Sarcina 1: timerul reacționează după un anumit INTERVAL de timp.
 * Se folosește schedule(TimerTask task, long delay) - o singură execuție, după "delay" ms.
 */
public class DelayTimerPanel extends JPanel {

    private final TimerApp app;
    private Timer timer;                       // firul de execuție al timerului
    private final JSpinner secondsSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 3600, 1));
    private final JLabel status = new JLabel("Inactiv", SwingConstants.CENTER);

    public DelayTimerPanel(TimerApp app) {
        this.app = app;
        setBorder(BorderFactory.createTitledBorder("1. Dupa un interval"));
        setLayout(new GridLayout(4, 1, 4, 4));

        JPanel row = new JPanel(new FlowLayout());
        row.add(new JLabel("Peste (sec):"));
        row.add(secondsSpinner);
        add(row);

        JButton start = new JButton("Porneste");
        JButton stop = new JButton("Anuleaza");
        add(start);
        add(stop);
        add(status);

        start.addActionListener(e -> startTimer());
        stop.addActionListener(e -> {
            stopTimer();
            status.setText("Anulat");
            app.log("[Interval] Timer anulat de utilizator (cancel).");
        });
    }

    private void startTimer() {
        stopTimer(); // un Timer anulat nu mai poate fi refolosit, deci creăm unul nou
        int seconds = (Integer) secondsSpinner.getValue();

        final Timer t = new Timer("DelayTimer", true);
        timer = t;
        // Acțiunea planificată: o clasă anonimă care extinde TimerTask
        t.schedule(new TimerTask() {
            @Override
            public void run() {
                Toolkit.getDefaultToolkit().beep();
                app.log("[Interval] Au trecut " + seconds + " secunde!");
                SwingUtilities.invokeLater(() -> status.setText("Executat"));
                t.cancel(); // execuție unică -> eliberăm firul timerului
            }
        }, seconds * 1000L);

        status.setText("Asteapta " + seconds + " s...");
        app.log("[Interval] Planificat peste " + seconds + " secunde (schedule(task, delay)).");
    }

    public synchronized void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}
