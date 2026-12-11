import javax.swing.*;
import java.awt.*;

public class ParkSmart {
    static class Spot {
        int id, distance;
        boolean available = true;

        Spot(int id, int distance) {
            this.id = id;
            this.distance = distance;
        }
    }

    static class Node {
        Spot spot;
        Node next;

        Node(Spot spot) {
            this.spot = spot;
        }
    }

    static Spot[] spots = new Spot[100];
    static int size = 0;
    static Node head;

    static boolean closer(Spot a, Spot b) {
        return a.distance < b.distance ||
                (a.distance == b.distance && a.id < b.id);
    }

    static void addSpot(int id, int distance) {
        Spot spot = new Spot(id, distance);
        spots[size] = spot;
        size++;

        Node node = new Node(spot);
        if (head == null || closer(spot, head.spot)) {
            node.next = head;
            head = node;
        } else {
            Node current = head;
            while (current.next != null &&
                    !closer(spot, current.next.spot)) {
                current = current.next;
            }
            node.next = current.next;
            current.next = node;
        }
    }

    static Spot searchArray() {
        Spot best = null;
        for (int i = 0; i < size; i++) {
            if (spots[i].available) {
                if (best == null || closer(spots[i], best)) {
                    best = spots[i];
                }
            }
        }
        return best;
    }

    static Spot searchList() {
        Node current = head;
        while (current != null) {
            if (current.spot.available) {
                return current.spot;
            }
            current = current.next;
        }
        return null;
    }

    static JButton[] buttons;
    static JLabel status;

    static void refresh(Spot recommended) {
        for (int i = 0; i < size; i++) {
            Spot spot = spots[i];
            Color color = spot.available ? Color.GREEN : Color.RED;
            if (spot == recommended) {
                color = Color.CYAN;
            }
            buttons[i].setBackground(color);
            buttons[i].setText("P" + spot.id + " - " + spot.distance + " m - " +
                    (spot.available ? "Free" : "Occupied"));
        }
    }

    static void findParking(boolean useArray) {
        long start = System.nanoTime();
        Spot result;
        if (useArray) {
            result = searchArray();
        } else {
            result = searchList();
        }
        long time = System.nanoTime() - start;
        refresh(result);
        String method = useArray ? "Array" : "Linked list";
        if (result == null) {
            status.setText(method + ": No available parking");
        } else {
            status.setText(method + ": P" + result.id + " (" +
                    result.distance + " m), " + time + " ns");
        }
    }

    static void showGUI() {
        JFrame frame = new JFrame("ParkSmart");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel parking = new JPanel(new GridLayout(2, 3, 8, 8));
        buttons = new JButton[size];
        status = new JLabel("Click a spot to change its availability.");

        for (int i = 0; i < size; i++) {
            Spot spot = spots[i];
            JButton button = new JButton();
            button.setOpaque(true);
            button.setBorderPainted(false);
            button.addActionListener(e -> {
                spot.available = !spot.available;
                refresh(null);
                status.setText("Parking status updated.");
            });
            buttons[i] = button;
            parking.add(button);
        }

        JButton arrayButton = new JButton("Search Array");
        arrayButton.addActionListener(e -> findParking(true));
        JButton listButton = new JButton("Search Linked List");
        listButton.addActionListener(e -> findParking(false));
        JPanel controls = new JPanel();
        controls.add(arrayButton);
        controls.add(listButton);

        frame.add(controls, BorderLayout.NORTH);
        frame.add(parking, BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);
        refresh(null);
        frame.setSize(760, 320);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        addSpot(1, 120);
        addSpot(2, 75);
        addSpot(3, 210);
        addSpot(4, 160);
        addSpot(5, 90);
        addSpot(6, 250);
        spots[1].available = false;

        if (args.length > 0 && args[0].equals("test")) {
            if (searchArray().id != 5 || searchList().id != 5) {
                throw new AssertionError("Nearest search failed");
            }
            spots[4].available = false;
            if (searchArray().id != 1 || searchList().id != 1) {
                throw new AssertionError("Update failed");
            }
            for (int i = 0; i < size; i++) {
                spots[i].available = false;
            }
            if (searchArray() != null || searchList() != null) {
                throw new AssertionError("Occupied test failed");
            }
            System.out.println("All 3 tests passed.");
        } else {
            SwingUtilities.invokeLater(ParkSmart::showGUI);
        }
    }
}
