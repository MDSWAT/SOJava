import javax.swing.*;
import java.awt.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Sarcina 2: timerul reacționează la un anumit MOMENT de timp (ora exactă).
 * Se folosește schedule(TimerTask task, Date time).
 */
public class AlarmTimerPanel extends JPanel {

    private final TimerApp app;
    private Timer timer;
    private final JSpinner hour = new JSpinner(new SpinnerNumberModel(0, 0, 23, 1));
    private final JSpinner minute = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    private final JSpinner second = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    private final JTextField message = new JTextField("Ora mesei!", 12);
    private final JLabel status = new JLabel("Inactiv", SwingConstants.CENTER);

    /** Acțiunea planificată, ca subclasă separată a lui TimerTask. */
    private class Alarma extends TimerTask {
        private final String mesaj;

        Alarma(String mesaj) {
            this.mesaj = mesaj;
        }

        @Override
        public void run() {
            Toolkit.getDefaultToolkit().beep();
            app.log("[Ora] ALARMA: " + mesaj);
            SwingUtilities.invokeLater(() -> {
                status.setText("Executat");
                JOptionPane.showMessageDialog(AlarmTimerPanel.this, mesaj, "Alarma",
                        JOptionPane.INFORMATION_MESSAGE);
            });
            stopTimer();
        }
    }

    public AlarmTimerPanel(TimerApp app) {
        this.app = app;
        setBorder(BorderFactory.createTitledBorder("2. La o anumita ora"));
        setLayout(new GridLayout(5, 1, 4, 4));

        // Implicit: ora curentă + 1 minut
        Calendar now = Calendar.getInstance();
        now.add(Calendar.MINUTE, 1);
        hour.setValue(now.get(Calendar.HOUR_OF_DAY));
        minute.setValue(now.get(Calendar.MINUTE));

        JPanel timeRow = new JPanel(new FlowLayout());
        timeRow.add(new JLabel("Ora:"));
        timeRow.add(hour);
        timeRow.add(new JLabel(":"));
        timeRow.add(minute);
        timeRow.add(new JLabel(":"));
        timeRow.add(second);
        add(timeRow);

        JPanel msgRow = new JPanel(new FlowLayout());
        msgRow.add(new JLabel("Mesaj:"));
        msgRow.add(message);
        add(msgRow);

        JButton start = new JButton("Seteaza alarma");
        JButton stop = new JButton("Anuleaza");
        add(start);
        add(stop);
        add(status);

        start.addActionListener(e -> startTimer());
        stop.addActionListener(e -> {
            stopTimer();
            status.setText("Anulat");
            app.log("[Ora] Alarma anulata (cancel).");
        });
    }

    private void startTimer() {
        stopTimer();

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, (Integer) hour.getValue());
        calendar.set(Calendar.MINUTE, (Integer) minute.getValue());
        calendar.set(Calendar.SECOND, (Integer) second.getValue());
        calendar.set(Calendar.MILLISECOND, 0);
        // Dacă ora a trecut deja azi, alarma se mută pe ziua următoare
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        Date ora = calendar.getTime();

        timer = new Timer("AlarmTimer", true);
        timer.schedule(new Alarma(message.getText()), ora);

        String text = String.format("%02d:%02d:%02d", (Integer) hour.getValue(),
                (Integer) minute.getValue(), (Integer) second.getValue());
        status.setText("Setata pentru " + text);
        app.log("[Ora] Alarma planificata pentru " + ora + " (schedule(task, Date)).");
    }

    public synchronized void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }
}
