import java.util.Random;

public class Benchmark {
    static final int[] SIZES = {100, 500, 1000, 2000, 5000};
    static final int TRIALS = 5;
    static volatile ParkSmart.Spot result;

    static void appendArray(ParkSmart.Spot spot) {
        ParkSmart.spots[ParkSmart.size++] = spot;
    }

    static void insertList(ParkSmart.Spot spot) {
        ParkSmart.Node node = new ParkSmart.Node(spot);
        if (ParkSmart.head == null || ParkSmart.closer(spot, ParkSmart.head.spot)) {
            node.next = ParkSmart.head;
            ParkSmart.head = node;
        } else {
            ParkSmart.Node current = ParkSmart.head;
            while (current.next != null &&
                    !ParkSmart.closer(spot, current.next.spot)) {
                current = current.next;
            }
            node.next = current.next;
            current.next = node;
        }
    }

    static void setup(int n) {
        ParkSmart.spots = new ParkSmart.Spot[n + 1];
        ParkSmart.size = 0;
        ParkSmart.head = null;
        Random random = new Random(270 + n);
        for (int i = 0; i < n; i++) {
            ParkSmart.Spot spot = new ParkSmart.Spot(i + 1, random.nextInt(10000));
            spot.available = random.nextBoolean();
            appendArray(spot);
            insertList(spot);
        }
    }

    static double search(boolean array) {
        long start = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            result = array ? ParkSmart.searchArray() : ParkSmart.searchList();
        }
        return (System.nanoTime() - start) / 10000.0;
    }

    static double insertion(boolean array) {
        long total = 0;
        ParkSmart.Node tail = ParkSmart.head;
        while (tail.next != null) tail = tail.next;
        for (int i = 0; i < 100; i++) {
            ParkSmart.Spot spot = new ParkSmart.Spot(ParkSmart.size + 1, 10001);
            long start = System.nanoTime();
            if (array) appendArray(spot);
            else insertList(spot);
            total += System.nanoTime() - start;
            // Restore the original structure outside the timed region.
            if (array) ParkSmart.spots[--ParkSmart.size] = null;
            else tail.next = null;
        }
        return total / 100.0;
    }

    static void measure(int n, boolean array, boolean searching) {
        setup(n);
        for (int i = 0; i < 3; i++) {
            if (searching) search(array);
            else insertion(array);
        }
        System.out.printf("%s\t%d", array ? "Array" : "List", n);
        double sum = 0;
        for (int i = 0; i < TRIALS; i++) {
            double time = searching ? search(array) : insertion(array);
            sum += time;
            System.out.printf("\t%.2f", time);
        }
        System.out.printf("\t%.2f%n", sum / TRIALS);
    }

    public static void main(String[] args) {
        java.util.Locale.setDefault(java.util.Locale.US);
        for (boolean searching : new boolean[]{true, false}) {
            System.out.println(searching ? "SEARCH (ns/op)" : "INSERTION (ns/op)");
            System.out.println("Method\tn\tT1\tT2\tT3\tT4\tT5\tMean");
            for (int n : SIZES) {
                measure(n, true, searching);
                measure(n, false, searching);
            }
        }
    }
}
