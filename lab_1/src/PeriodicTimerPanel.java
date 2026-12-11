import javax.swing.*;
import java.awt.*;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Sarcina 3: timerul reacționează cu o PERIOADĂ indicată (execuții repetate).
 * Utilizatorul alege modul:
 *   - schedule(task, delay, period)            -> întârziere fixă
 *   - scheduleAtFixedRate(task, delay, period) -> rată fixă
 * Timerul se oprește singur după numărul maxim de execuții (cancel() din run())
 * sau forțat, cu butonul "Opreste".
 */
public class PeriodicTimerPanel extends JPanel {

    private final TimerApp app;
    private Timer timer;
    private final JSpinner periodMs = new JSpinner(new SpinnerNumberModel(1000, 100, 60000, 100));
    private final JSpinner maxTicks = new JSpinner(new SpinnerNumberModel(10, 1, 1000, 1));
    private final JCheckBox fixedRate = new JCheckBox("scheduleAtFixedRate", true);
    private final JProgressBar progress = new JProgressBar(0, 10);

    public PeriodicTimerPanel(TimerApp app) {
        this.app = app;
        setBorder(BorderFactory.createTitledBorder("3. Cu o perioada"));
        setLayout(new GridLayout(6, 1, 4, 4));

        JPanel r1 = new JPanel(new FlowLayout());
        r1.add(new JLabel("Perioada (ms):"));
        r1.add(periodMs);
        add(r1);

        JPanel r2 = new JPanel(new FlowLayout());
        r2.add(new JLabel("Executii:"));
        r2.add(maxTicks);
        add(r2);

        add(fixedRate);

        JButton start = new JButton("Porneste");
        JButton stop = new JButton("Opreste");
        add(start);
        add(stop);

        progress.setStringPainted(true);
        add(progress);

        start.addActionListener(e -> startTimer());
        stop.addActionListener(e -> {
            stopTimer();
            app.log("[Perioada] Oprit fortat (cancel).");
        });
    }

    private void startTimer() {
        stopTimer();
        long period = ((Integer) periodMs.getValue()).longValue();
        int max = (Integer) maxTicks.getValue();
        progress.setMaximum(max);
        progress.setValue(0);

        TimerTask task = new TimerTask() {
            private int count = 0;

            @Override
            public void run() {
                count++;
                final int c = count;
                SwingUtilities.invokeLater(() -> progress.setValue(c));
                app.log("[Perioada] Executia " + c + "/" + max);
                if (c >= max) {
                    app.log("[Perioada] Terminat - timerul se opreste singur.");
                    stopTimer();
                }
            }
        };

        timer = new Timer("PeriodicTimer", true);
        if (fixedRate.isSelected()) {
            timer.scheduleAtFixedRate(task, 0, period);
            app.log("[Perioada] Pornit: scheduleAtFixedRate(task, 0, " + period + ")");
        } else {
            timer.schedule(task, 0, period);
            app.log("[Perioada] Pornit: schedule(task, 0, " + period + ")");
        }
    }

    public synchronized void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}
