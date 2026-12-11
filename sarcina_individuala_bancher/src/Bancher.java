import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Lucrarea de laborator nr. 6 - Algoritmul Bancher.
 * Varianta 13, subgrupa 1:  X = 13 + 1 = 14 procese,  Y = 13 + 1 + 3 = 17 tipuri de resurse.
 *
 * Clase:
 *   StareBancher      - datele unei stari (E, C, R) si verificarea starii de siguranta (P, A, suita fiabila)
 *   StareStabila      - matricele pentru varianta cu stare stabila (sigura)
 *   StareNestabila    - matricele pentru varianta cu stare nestabila (nesigura)
 *   Sincronizare      - monitorul care aloca resursele firelor de executie dupa algoritmul Bancher
 *   Proces            - firul de executie al unui proces, cu timp de utilizare a resurselor
 *   TestBancher       - testele pentru starea stabila si cea nestabila
 *
 * Compilare: javac Bancher.java      Rulare: java Bancher
 */
public class Bancher {
    static final int VARIANTA = 13, SUBGRUPA = 1;
    static final int X = VARIANTA + SUBGRUPA;          // numarul de procese
    static final int Y = VARIANTA + SUBGRUPA + 3;      // numarul de tipuri de resurse

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Algoritmul Bancher: X = " + X + " procese, Y = " + Y + " tipuri de resurse\n");

        TestBancher.ruleaza();

        System.out.println("\n========== Simulare cu fire de executie (stare stabila) ==========");
        StareBancher s = new StareStabila();
        Sincronizare banca = new Sincronizare(s);
        List<Proces> procese = new ArrayList<Proces>();
        for (int i = 0; i < X; i++) {
            int timp = 300 + 100 * (i % 5);            // timpul de utilizare a resurselor, ms
            procese.add(new Proces(i, banca, timp));
        }
        long t0 = System.currentTimeMillis();
        for (Proces p : procese) p.start();
        for (Proces p : procese) p.join();
        System.out.println("Toate cele " + X + " procese s-au finalizat in " + (System.currentTimeMillis() - t0)
                + " ms. Resurse disponibile la final: " + Arrays.toString(banca.disponibile()));
        System.out.println("Ordinea de finalizare: " + banca.ordine());
    }
}

/** Starea sistemului: E (existente), C (alocate curent), R (necesare in plus pana la final). */
class StareBancher {
    final int n, m;
    final int[] e;          // resursele existente
    final int[][] c;        // starea curenta (resurse ocupate)
    final int[][] r;        // resursele necesare in plus

    StareBancher(int[] e, int[][] c, int[][] r) {
        this.e = e; this.c = c; this.r = r;
        this.n = c.length; this.m = e.length;
    }

    /** P - resursele utilizate: suma pe coloane a matricei C. */
    int[] vectorP() {
        int[] p = new int[m];
        for (int i = 0; i < n; i++) for (int j = 0; j < m; j++) p[j] += c[i][j];
        return p;
    }

    /** A - resursele disponibile: A = E - P. */
    int[] vectorA() {
        int[] p = vectorP(), a = new int[m];
        for (int j = 0; j < m; j++) a[j] = e[j] - p[j];
        return a;
    }

    /** Starea este realizabila daca A >= 0. */
    boolean realizabila() {
        for (int x : vectorA()) if (x < 0) return false;
        return true;
    }

    /**
     * Verificarea starii de securitate: se cauta repetat un proces cu R[i] <= A,
     * se simuleaza finalizarea lui (A += C[i]). Intoarce suita fiabila sau null daca starea e nesigura.
     */
    List<Integer> suitaFiabila() {
        int[] a = vectorA();
        boolean[] gata = new boolean[n];
        List<Integer> suita = new ArrayList<Integer>();
        boolean gasit = true;
        while (gasit) {
            gasit = false;
            for (int i = 0; i < n; i++) {
                if (!gata[i] && maiMicSauEgal(r[i], a)) {
                    for (int j = 0; j < m; j++) a[j] += c[i][j];
                    gata[i] = true;
                    suita.add(i + 1);
                    gasit = true;
                }
            }
        }
        return suita.size() == n ? suita : null;
    }

    boolean sigura() { return realizabila() && suitaFiabila() != null; }

    static boolean maiMicSauEgal(int[] u, int[] v) {
        for (int j = 0; j < u.length; j++) if (u[j] > v[j]) return false;
        return true;
    }

    void afiseaza(String titlu) {
        System.out.println("---- " + titlu + " ----");
        System.out.println("E = " + Arrays.toString(e));
        System.out.println("C (resurse ocupate) =");
        for (int i = 0; i < n; i++) System.out.println(String.format("  P%-2d %s", i + 1, Arrays.toString(c[i])));
        System.out.println("R (resurse necesare) =");
        for (int i = 0; i < n; i++) System.out.println(String.format("  P%-2d %s", i + 1, Arrays.toString(r[i])));
        System.out.println("P = " + Arrays.toString(vectorP()));
        System.out.println("A = " + Arrays.toString(vectorA()));
    }

    /**
     * Genereaza (determinist, cu seed) matrice C si R de dimensiunea n x m si vectorul E minim
     * pentru care ordinea 1..n este o suita fiabila; 'lipsa' se scade din E pentru o stare nestabila.
     */
    static StareBancher genereaza(int n, int m, long seed, int lipsa) {
        Random rnd = new Random(seed);
        int[][] c = new int[n][m], r = new int[n][m];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++) { c[i][j] = rnd.nextInt(3); r[i][j] = rnd.nextInt(4); }
        int[] p = new int[m], aMin = new int[m];
        for (int j = 0; j < m; j++) {
            int eliberat = 0;
            for (int i = 0; i < n; i++) {
                p[j] += c[i][j];
                aMin[j] = Math.max(aMin[j], r[i][j] - eliberat);
                eliberat += c[i][j];
            }
        }
        int[] e = new int[m];
        for (int j = 0; j < m; j++) e[j] = p[j] + aMin[j];
        if (lipsa > 0) for (int j = 0; j < m; j++) e[j] = Math.max(p[j], e[j] - lipsa);
        return new StareBancher(e, c, r);
    }
}

/** Varianta cu stare stabila (sigura): exista o suita fiabila completa. */
class StareStabila extends StareBancher {
    StareStabila() { this(StareBancher.genereaza(Bancher.X, Bancher.Y, 13, 0)); }
    private StareStabila(StareBancher s) { super(s.e, s.c, s.r); }
}

/** Varianta cu stare nestabila (nesigura): aceleasi C si R, dar mai putine resurse existente. */
class StareNestabila extends StareBancher {
    StareNestabila() { this(StareBancher.genereaza(Bancher.X, Bancher.Y, 13, 2)); }
    private StareNestabila(StareBancher s) { super(s.e, s.c, s.r); }
}

/** Clasa de sincronizare: aloca resurse firelor de executie doar daca starea ramane sigura. */
class Sincronizare {
    private final StareBancher s;
    private final int[] disp;
    private final List<Integer> ordine = new ArrayList<Integer>();
    private static final DateTimeFormatter T = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    Sincronizare(StareBancher s) { this.s = s; this.disp = s.vectorA(); }

    static String ora() { return LocalTime.now().format(T); }

    /** Cererea procesului i pentru resursele necesare R[i]; asteapta pana cand alocarea este sigura. */
    synchronized void cere(int i) throws InterruptedException {
        boolean anuntat = false;
        while (!alocareSigura(i)) {
            if (!anuntat) {
                System.out.println(ora() + "  P" + (i + 1) + " cere " + Arrays.toString(s.r[i])
                        + " -> alocare nesigura, asteapta. Disponibil: " + Arrays.toString(disp));
                anuntat = true;
            }
            wait();
        }
        for (int j = 0; j < s.m; j++) { disp[j] -= s.r[i][j]; s.c[i][j] += s.r[i][j]; s.r[i][j] = 0; }
        System.out.println(ora() + "  P" + (i + 1) + " a primit resursele. Disponibil: " + Arrays.toString(disp));
    }

    /** Procesul i se termina si elibereaza tot ce detine; firele care asteapta sunt trezite. */
    synchronized void elibereaza(int i) {
        for (int j = 0; j < s.m; j++) { disp[j] += s.c[i][j]; s.c[i][j] = 0; }
        ordine.add(i + 1);
        System.out.println(ora() + "  P" + (i + 1) + " a eliberat resursele. Disponibil: " + Arrays.toString(disp));
        notifyAll();
    }

    /** Simuleaza alocarea si verifica daca noua stare este fiabila (algoritmul Bancher). */
    private boolean alocareSigura(int i) {
        if (!StareBancher.maiMicSauEgal(s.r[i], disp)) return false;
        int[] a = disp.clone();
        int[][] c = new int[s.n][], r = new int[s.n][];
        for (int k = 0; k < s.n; k++) { c[k] = s.c[k].clone(); r[k] = s.r[k].clone(); }
        for (int j = 0; j < s.m; j++) { a[j] -= r[i][j]; c[i][j] += r[i][j]; r[i][j] = 0; }
        int[] e = new int[s.m];
        for (int j = 0; j < s.m; j++) { e[j] = a[j]; for (int k = 0; k < s.n; k++) e[j] += c[k][j]; }
        return new StareBancher(e, c, r).sigura();
    }

    synchronized int[] disponibile() { return disp.clone(); }
    synchronized List<Integer> ordine() { return new ArrayList<Integer>(ordine); }
}

/** Firul de executie al unui proces: cere resursele, le foloseste un timp dat, apoi le elibereaza. */
class Proces extends Thread {
    private final int id, timpUtilizare;
    private final Sincronizare banca;

    Proces(int id, Sincronizare banca, int timpUtilizare) {
        super("P" + (id + 1));
        this.id = id; this.banca = banca; this.timpUtilizare = timpUtilizare;
    }

    @Override public void run() {
        try {
            banca.cere(id);
            System.out.println(Sincronizare.ora() + "  " + getName() + " foloseste resursele " + timpUtilizare + " ms");
            sleep(timpUtilizare);
            banca.elibereaza(id);
            System.out.println(Sincronizare.ora() + "  " + getName() + " s-a finalizat");
        } catch (InterruptedException ex) {
            System.out.println(getName() + " intrerupt: " + ex);
        }
    }
}

/** Teste pentru cele doua variante (fara biblioteci externe). */
class TestBancher {
    static int trecute = 0, total = 0;

    static void verifica(String nume, boolean conditie) {
        total++;
        if (conditie) trecute++;
        System.out.println((conditie ? "[TRECUT] " : "[ESUAT]  ") + nume);
    }

    static void ruleaza() {
        StareBancher stabila = new StareStabila();
        stabila.afiseaza("Varianta 1: stare stabila");
        List<Integer> suita = stabila.suitaFiabila();
        System.out.println("Suita fiabila: " + suita);
        verifica("Stare stabila: dimensiuni " + Bancher.X + " x " + Bancher.Y,
                stabila.n == Bancher.X && stabila.m == Bancher.Y);
        verifica("Stare stabila: este realizabila (A >= 0)", stabila.realizabila());
        verifica("Stare stabila: exista suita fiabila completa", suita != null && suita.size() == Bancher.X);
        verifica("Stare stabila: sigura() == true", stabila.sigura());

        System.out.println();
        StareBancher nestabila = new StareNestabila();
        nestabila.afiseaza("Varianta 2: stare nestabila");
        List<Integer> s2 = nestabila.suitaFiabila();
        System.out.println("Suita fiabila: " + (s2 == null ? "nu exista -> STARE NESTABILA" : s2.toString()));
        verifica("Stare nestabila: este realizabila (A >= 0)", nestabila.realizabila());
        verifica("Stare nestabila: nu exista suita fiabila completa", s2 == null);
        verifica("Stare nestabila: sigura() == false", !nestabila.sigura());

        System.out.println("\nTeste: " + trecute + "/" + total + " trecute");
    }
}
