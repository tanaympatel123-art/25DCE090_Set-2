
class ItemUnavailableException extends Exception {
    public ItemUnavailableException(String item) {
        super(item + " is not on the menu.");
    }
}

final class Menu {
    private Menu() {}

    public static int price(String item) throws ItemUnavailableException {
        switch (item) {
            case "Pizza":
                return 300;
            case "Pasta":
                return 250;
            case "Soup":
                return 150;
            default:
                throw new ItemUnavailableException(item);
        }
    }
}

class DaySales {
    private int billCount = 0;
    private int total = 0;

    public synchronized int issueBill(int amount) {
        billCount++;
        total += amount;
        return billCount;
    }

    public synchronized int getBillCount() {
        return billCount;
    }

    public synchronized int getTotal() {
        return total;
    }
}

abstract class Counter implements Runnable {
    private String name;
    private String[] items;
    private DaySales sales;

    private int bills = 0;
    private int rejected = 0;
    private int amount = 0;

    public Counter(String name, String[] items, DaySales sales) {
        this.name = name;
        this.items = items;
        this.sales = sales;
    }

    abstract int extraCharge();

    @Override
    public void run() {
        for (String item : items) {
            try {
                int price = Menu.price(item) + extraCharge();

                Thread.sleep(50);

                int billNo = sales.issueBill(price);

                bills++;
                amount += price;

                System.out.println(
                    String.format("B%02d", billNo) +
                    " " + name + " " + item +
                    " Rs. " + price
                );

            } catch (ItemUnavailableException e) {
                rejected++;
                System.out.println(name + " rejected: " + e.getMessage());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public String getName() {
        return name;
    }

    public int getBills() {
        return bills;
    }

    public int getRejected() {
        return rejected;
    }

    public int getAmount() {
        return amount;
    }
}

class DineInCounter extends Counter {
    public DineInCounter(String[] items, DaySales sales) {
        super("Dine-in", items, sales);
    }

    @Override
    int extraCharge() {
        return 20;
    }
}

class OnlineCounter extends Counter {
    public OnlineCounter(String[] items, DaySales sales) {
        super("Online", items, sales);
    }

    @Override
    int extraCharge() {
        return 40;
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {

        DaySales sales = new DaySales();

        Counter[] counters = {
            new DineInCounter(
                new String[]{"Pizza", "Soup", "Sushi", "Pasta"},
                sales
            ),

            new OnlineCounter(
                new String[]{"Soup", "Pasta", "Burger", "Pizza"},
                sales
            )
        };

        Thread[] threads = new Thread[counters.length];

        for (int i = 0; i < counters.length; i++) {
            threads[i] = new Thread(counters[i],
                                    counters[i].getName());
            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }

        int totalRejected = 0;

        System.out.println("---- Day summary ----");

        for (Counter c : counters) {
            System.out.println(
                c.getName() + ": " +
                c.getBills() + " bill(s), " +
                c.getRejected() + " rejected, Rs. " +
                c.getAmount()
            );

            totalRejected += c.getRejected();
        }

        System.out.println("Total bills: " + sales.getBillCount());
        System.out.println("Rejected: " + totalRejected);
        System.out.println("Day total: Rs. " + sales.getTotal());
    }
}
