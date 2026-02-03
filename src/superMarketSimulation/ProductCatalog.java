package superMarketSimulation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ProductCatalog {
    private List<Product> products = new ArrayList<>();
    public List<Product> selledones = new ArrayList<>();
    private Random rand = new Random();
    private java.util.Map<String, Integer> soldCounts = new java.util.HashMap<>();
    
    public ProductCatalog() {
        products.add(new Product("Apple", 1.0));
        products.add(new Product("Bread", 2.5));
        products.add(new Product("Milk", 1.8));
        products.add(new Product("Soda", 1.2));
        products.add(new Product("Chips", 2.0));
        products.add(new Product("Toothpaste", 3.0));
        products.add(new Product("Shampoo", 4.5));
    }

    public List<Product> getRandomProducts(int count) {
        List<Product> selection = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Product selected = products.get(rand.nextInt(products.size()));
            selection.add(selected);
            soldCounts.put(selected.getName(), soldCounts.getOrDefault(selected.getName(), 0) + 1);
        }
        return selection;
    }
    
    public void recordSale(List<Product> soldProducts) {
        for (Product p : soldProducts) {
            soldCounts.put(p.getName(), soldCounts.getOrDefault(p.getName(), 0) + 1);
        }
    }
    public void printSoldSummary() {
        System.out.println("=== Şu Ana Kadarki Toplam Satılan Ürünler ===");
        for (String name : soldCounts.keySet()) {
            System.out.printf("%s: %d adet\n", name, soldCounts.get(name));
        }
    }
    
    public void countSale(Product p) {
        soldCounts.put(p.getName(), soldCounts.getOrDefault(p.getName(), 0) + 1);
    }
}
