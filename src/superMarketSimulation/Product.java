package superMarketSimulation;

public class Product {
    private String name;
    private double price;

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    private static final java.util.Map<String, Integer> totalCounts = new java.util.HashMap<>();

    public static void incrementTotalCount(String name) {
        totalCounts.put(name, totalCounts.getOrDefault(name, 0) + 1);
    }

    public static void printTotalCounts() {
        System.out.println("=== Genel Ürün Satış Sayısı ===");
        for (String name : totalCounts.keySet()) {
            System.out.printf("%s: %d adet%n", name, totalCounts.get(name));
        }
    }
    
    public String getName() { return name; }
    public double getPrice() { return price; }
}


