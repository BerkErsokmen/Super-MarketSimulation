package superMarketSimulation;

import repast.simphony.engine.schedule.ScheduledMethod;
import repast.simphony.space.grid.Grid;
import repast.simphony.space.grid.GridPoint;
import repast.simphony.context.Context;
import repast.simphony.engine.environment.RunEnvironment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {
    private Vendor vendor;
    private ProductCatalog catalog;
    private List<Product> basket;
    private int shoppingTime;
    private double enterTime;
    private double queueEnterTime;
    private boolean isShopping = true;
    private boolean isWalkingToQueue = false;
    private boolean isInQueue = false;
    private boolean isDone = false;
    private int checkoutTimeRemaining = 0;
    private Grid<Object> grid;
    private Context<Object> context;
    private GridPoint targetQueueSpot = null;
    private static final java.util.Map<String, Integer> totalItemCounts = new java.util.HashMap<>();
    private int namee;
    private static int counter = 0;
    private static int ccounter =0;

    public Customer(Vendor vendor, ProductCatalog catalog, Grid<Object> grid, Context<Object> context) {
        this.vendor = vendor;
        this.catalog = catalog;
        this.grid = grid;
        this.context = context;
        this.enterTime = RunEnvironment.getInstance().getCurrentSchedule().getTickCount() + 1;

        int items = (int) (Math.random() * 5) + 1;
        this.basket = catalog.getRandomProducts(items);
        this.shoppingTime = (int) (Math.random() * 20) + 30;
        this.namee = ++counter;
    }

    @ScheduledMethod(start = 1, interval = 1)
    public void step() {
        double currentTick = RunEnvironment.getInstance().getCurrentSchedule().getTickCount();

        if (isDone) return;

        if (isShopping) {
            moveRandomly();
            shoppingTime--;
            if (shoppingTime <= 0) {
                isShopping = false;
                isWalkingToQueue = true;
            }
        } else if (isWalkingToQueue) {
            for (int i = 0; ; i++) {
                GridPoint pt = vendor.getQueueSpot(i);
                if (grid.getObjectAt(pt.getX(), pt.getY()) == null) {
                    targetQueueSpot = pt;
                    break;
                }
            }

            if (targetQueueSpot != null) {
                walkTo(targetQueueSpot.getX(), targetQueueSpot.getY());
                if (isAt(targetQueueSpot.getX(), targetQueueSpot.getY())) {
                    isWalkingToQueue = false;
                    isInQueue = true;
                    queueEnterTime = currentTick;
                }
            }
        } else if (isInQueue) {
            if (vendor.isCustomerAtCheckout(this)) {
                if (checkoutTimeRemaining == 0) {
                    checkoutTimeRemaining = basket.size() * 5;
                }
                checkoutTimeRemaining--;
                if (checkoutTimeRemaining <= 0) {
                    checkout();
                    moveQueueForward();
                }
            }
        }
    }

    private void moveQueueForward() {
        GridPoint vendorPt = vendor.getLocation();
        for (int i = 1; ; i++) {
            GridPoint currentSpot = vendor.getQueueSpot(i);
            Object obj = grid.getObjectAt(currentSpot.getX(), currentSpot.getY());
            if (obj instanceof Customer c) {
                GridPoint nextSpot = vendor.getQueueSpot(i - 1);
                if (grid.getObjectAt(nextSpot.getX(), nextSpot.getY()) == null) {
                    grid.moveTo(c, nextSpot.getX(), nextSpot.getY());
                }
            } else {
                break;
            }
        }
    }



    private void moveRandomly() {
        GridPoint pt = grid.getLocation(this);
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        List<int[]> shuffled = new ArrayList<>();
        Collections.addAll(shuffled, directions);
        Collections.shuffle(shuffled);

        for (int[] d : shuffled) {
            int nx = pt.getX() + d[0];
            int ny = pt.getY() + d[1];

            if (nx >= 0 && nx < grid.getDimensions().getWidth() &&
                ny >= 0 && ny < grid.getDimensions().getHeight()) {
                Object atNew = grid.getObjectAt(nx, ny);
                if (atNew == null || !(atNew instanceof Shelf || atNew instanceof Customer || atNew instanceof Vendor)) {
                    grid.moveTo(this, nx, ny);
                    return;
                }
            }
        }
    }

    private void walkTo(int x, int y) {
        GridPoint pt = grid.getLocation(this);
        int dx = Integer.compare(x, pt.getX());
        int dy = Integer.compare(y, pt.getY());

        List<int[]> directions = new ArrayList<>();

        if (dx != 0) directions.add(new int[]{dx, 0});
        if (dy != 0) directions.add(new int[]{0, dy});

        directions.add(new int[]{dx, dy});
        directions.add(new int[]{-dy, dx});
        directions.add(new int[]{dy, -dx});

        for (int[] d : directions) {
            int nx = pt.getX() + d[0];
            int ny = pt.getY() + d[1];
            if (nx >= 0 && nx < grid.getDimensions().getWidth() &&
                ny >= 0 && ny < grid.getDimensions().getHeight()) {

                Object atNext = grid.getObjectAt(nx, ny);
                if (atNext == null || !(atNext instanceof Shelf || atNext instanceof Customer || atNext instanceof Vendor)) {
                    grid.moveTo(this, nx, ny);
                    return;
                }
            }
        }
    }

    private boolean isAt(int x, int y) {
        GridPoint pt = grid.getLocation(this);
        return pt.getX() == x && pt.getY() == y;
    }

    public void checkout() {
        int itemCount = (int) (Math.random() * 5) + 1;
        basket = catalog.getRandomProducts(itemCount);

        double exitTime = RunEnvironment.getInstance().getCurrentSchedule().getTickCount() + 1;
        double totalTime = exitTime - enterTime;
        double waitTime = exitTime - queueEnterTime;
        double walkingTime = queueEnterTime - enterTime;

        double totalCost = 0.0;
        StringBuilder itemSummary = new StringBuilder();

        for (Product p : basket) {
            totalCost += p.getPrice();
            itemSummary.append(String.format("%s ($%.2f), ", p.getName(), p.getPrice()));
            totalItemCounts.put(p.getName(), totalItemCounts.getOrDefault(p.getName(), 0) + 1);
            Product.incrementTotalCount(p.getName());
        }

        if (itemSummary.length() > 0) {
            itemSummary.setLength(itemSummary.length() - 2);
        }

        System.out.printf(
            "\nCustomer done. Items: %d | Total Cost: $%.2f | Queue Enter Time: %.2f | Walking Time: %.2f | Wait Time: %.2f | Total Time: %.2f | Enter Time: %.2f | Exit Time: %.2f | Products: [%s]%n",
            basket.size(), totalCost,
            queueEnterTime, walkingTime, waitTime, totalTime, enterTime, exitTime,
            itemSummary.toString()
        );
        Product.printTotalCounts();
        
        catalog.printSoldSummary();

        printTotalItemCounts();
        isDone = true;
        context.remove(this);
    }


    public static void printTotalItemCounts() {
        System.out.println("=== Total Items Bought by Type ===");
        for (String name : totalItemCounts.keySet()) {
            System.out.printf("%s: %d\n", name, totalItemCounts.get(name));
        }
    }


    
    public int getBasketSize() {
        return basket.size();
    }
    
 
    
    public int getNamee() {
    	return namee;
    }
}
