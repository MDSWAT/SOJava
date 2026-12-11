import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Lucrarea de laborator 1 - Planificarea activității proceselor utilizînd Timer-ul.
 *
 * Fereastra principală. Conține trei panouri, fiecare cu propriul java.util.Timer:
 *   1. DelayTimerPanel    - reacționează după un anumit interval de timp  -> schedule(task, delay)
 *   2. AlarmTimerPanel    - reacționează la un anumit moment (ora exactă) -> schedule(task, Date)
 *   3. PeriodicTimerPanel - reacționează cu o perioadă indicată           -> schedule / scheduleAtFixedRate(task, delay, period)
 *
 * Fiecare panou poate fi implementat de un alt membru al echipei, în ramura lui Git.
 */
public class TimerApp extends JFrame {

    private final JTextArea logArea = new JTextArea(12, 50);
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("HH:mm:ss");

    private final DelayTimerPanel delayPanel;
    private final AlarmTimerPanel alarmPanel;
    private final PeriodicTimerPanel periodicPanel;

    public TimerApp() {
        super("Lab 1 - Timer si TimerTask");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        delayPanel = new DelayTimerPanel(this);
        alarmPanel = new AlarmTimerPanel(this);
        periodicPanel = new PeriodicTimerPanel(this);

        JPanel timers = new JPanel(new GridLayout(1, 3, 8, 8));
        timers.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        timers.add(delayPanel);
        timers.add(alarmPanel);
        timers.add(periodicPanel);
        add(timers, BorderLayout.CENTER);

        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Jurnal evenimente"));
        add(scroll, BorderLayout.SOUTH);

        // La închiderea ferestrei oprim forțat toate timerele (cancel), apoi aplicația.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                delayPanel.stopTimer();
                alarmPanel.stopTimer();
                periodicPanel.stopTimer();
                dispose();
                System.exit(0);
            }
        });

        pack();
        setLocationRelativeTo(null);
        log("Aplicatia a pornit.");
    }

    /**
     * Scrie un mesaj în jurnal. Metoda poate fi apelată din firul unui java.util.Timer,
     * de aceea actualizarea interfeței se face prin SwingUtilities.invokeLater (firul Swing).
     */
    public void log(String msg) {
        String line = "[" + TIME_FMT.format(new Date()) + "] " + msg;
        System.out.println(line);
        SwingUtilities.invokeLater(() -> {
            logArea.append(line + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TimerApp().setVisible(true));
    }
}
