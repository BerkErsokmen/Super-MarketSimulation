package superMarketSimulation;

import repast.simphony.context.Context;
import repast.simphony.context.space.grid.GridFactoryFinder;
import repast.simphony.dataLoader.ContextBuilder;
import repast.simphony.space.grid.*;
import repast.simphony.engine.environment.RunEnvironment;

public class SuperMarketSimulationContextBuilder implements ContextBuilder<Object> {

	private int gridHeight = 15;
	private int gridWidth = 12;
	
    @Override
    public Context<Object> build(Context<Object> context) {
        context.setId("superMarketSimulation");

        Grid<Object> grid = GridFactoryFinder.createGridFactory(null)
                .createGrid("grid", context,
                        new GridBuilderParameters<>(
                                new WrapAroundBorders(),
                                new SimpleGridAdder<>(),
                                true, gridWidth, gridHeight));
        
        

        ProductCatalog catalog = new ProductCatalog();
        Vendor vendor = new Vendor();
        context.add(vendor);
        vendor.setGrid(grid);
        grid.moveTo(vendor, 0, gridHeight - 1);
        
        for (int rowStartY = 3; rowStartY < gridHeight - 3; rowStartY += 6) {
            for (int x = 3; x <= gridWidth - 9; x += 9) {
                for (int dx = 0; dx < 6; dx++) {
                    for (int dy = 0; dy < 2; dy++) {
                        Shelf shelf = new Shelf();
                        context.add(shelf);
                        grid.moveTo(shelf, x + dx, rowStartY + dy);
                    }
                }
            }
        }

        CustomerSpawner spawner = new CustomerSpawner(vendor, catalog, grid, context, 10);
        context.add(spawner);
        
        RunEnvironment.getInstance().endAt(6000);


        return context;
    }
}
