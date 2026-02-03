package superMarketSimulation;

import repast.simphony.space.grid.Grid;
import repast.simphony.space.grid.GridPoint;

public class Vendor {
    private Grid<Object> grid;

    public void setGrid(Grid<Object> grid) {
        this.grid = grid;
    }

    public GridPoint getLocation() {
        return grid.getLocation(this);
    }

    public GridPoint getQueueSpot(int position) {
        GridPoint vendorPt = grid.getLocation(this);
        return new GridPoint(vendorPt.getX(), vendorPt.getY() - 1 - position);
    }

    public boolean isCustomerAtCheckout(Customer customer) {
        GridPoint vendorPt = getLocation();
        GridPoint customerPt = grid.getLocation(customer);
        return customerPt.getX() == vendorPt.getX() &&
               customerPt.getY() == vendorPt.getY() - 1;
    }

    public boolean isSpotFree(int position) {
        GridPoint pt = getQueueSpot(position);
        return grid.getObjectAt(pt.getX(), pt.getY()) == null;
    }
}
