package superMarketSimulation;

import repast.simphony.engine.environment.RunEnvironment;
import repast.simphony.engine.schedule.ISchedule;
import repast.simphony.engine.schedule.ScheduleParameters;
import repast.simphony.space.grid.Grid;
import repast.simphony.context.Context;

import java.util.Random;

public class CustomerSpawner {
    private Vendor vendor;
    private ProductCatalog catalog;
    private Grid<Object> grid;
    private Context<Object> context;
    private int maxCustomers;
    private int spawnedCustomers = 0;
    private Random rand = new Random();

    public CustomerSpawner(Vendor vendor, ProductCatalog catalog, Grid<Object> grid, Context<Object> context, int maxCustomers) {
        this.vendor = vendor;
        this.catalog = catalog;
        this.grid = grid;
        this.context = context;
        this.maxCustomers = maxCustomers;

        scheduleNextSpawn(RunEnvironment.getInstance().getCurrentSchedule().getTickCount() + 1);
    }

    public void spawnCustomer() {
        if (spawnedCustomers >= maxCustomers) return;

        Customer customer = new Customer(vendor, catalog, grid, context);
        context.add(customer);
        grid.moveTo(customer, 0, 0);
        spawnedCustomers++;

        double nextTime = RunEnvironment.getInstance().getCurrentSchedule().getTickCount() + rand.nextInt(16) + 5;
        scheduleNextSpawn(nextTime);
    }

    private void scheduleNextSpawn(double tickTime) {
        ISchedule schedule = RunEnvironment.getInstance().getCurrentSchedule();
        ScheduleParameters params = ScheduleParameters.createOneTime(tickTime);
        schedule.schedule(params, this, "spawnCustomer");
    }
}
