import java.awt.Font;
import java.util.Calendar;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class MultiTimerApp {
    public static void main(String[] args) {
        // Interfața: o fereastră cu un text care se schimbă
        JFrame frame = new JFrame("Timer");
        JLabel label = new JLabel("Start...", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 22));
        frame.add(label);
        frame.setSize(450, 150);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        // Timer 1: reacționează după un interval de timp (o singură dată, peste 5 secunde)
        Timer t1 = new Timer();
        t1.schedule(new TimerTask() {
            public void run() {
                System.out.println("Au trecut 5 secunde ( Timer 1 )"); // Timer 1: se executa o singura data
                SwingUtilities.invokeLater(() -> label.setText("Au trecut 5 secunde"));
                t1.cancel();
            }
        }, 5000);

        // Timer 2: reacționează la un anumit moment (acum + 10 secunde, ca să poți testa ușor)
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.SECOND, 10);
        Date ora = cal.getTime();
        Timer t2 = new Timer();
        t2.schedule(new TimerTask() {
            public void run() {
                System.out.println("Ora programata a sosit!");
                SwingUtilities.invokeLater(() -> label.setText("Ora programata a sosit!"));
                t2.cancel();
            }
        }, ora);

        // Timer 3: reacționează periodic (la fiecare secundă), se oprește după 15 execuții
        Timer t3 = new Timer();
        t3.scheduleAtFixedRate(new TimerTask() {
            int count = 0;
            public void run() {
                count++;
                final int n = count;
                System.out.println("Tick " + n);
                SwingUtilities.invokeLater(() -> label.setText("Tick " + n));
                if (n >= 15) {
                    t3.cancel();
                    SwingUtilities.invokeLater(() -> frame.dispose());
                }
            }
        }, 0, 1000);
    }
}
