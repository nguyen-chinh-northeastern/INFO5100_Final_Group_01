package Business.WorkQueue;

/**
 *
 * @author Chinh Nguyen
 */
public class CrossBorderOrderRequest extends WorkRequest {

    private static int counter = 1000;

    private String orderId;
    private String foodItem;
    private String destinationCountry;

    public CrossBorderOrderRequest(String foodItem, String destinationCountry) {
        super();
        this.orderId = "ORD-" + (++counter);
        this.foodItem = foodItem;
        this.destinationCountry = destinationCountry;
        this.setStatus("Submitted");
        this.setMessage(foodItem + " -> " + destinationCountry);
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public String getFoodItem() {
        return foodItem;
    }
    
    public void setFoodItem(String foodItem) {
        this.foodItem = foodItem;
    }
    
    public String getDestinationCountry() {
        return destinationCountry;
    }
    
    public void setDestinationCountry(String destinationCountry) {
        this.destinationCountry = destinationCountry;
    }

    @Override
    public String toString() {
        return orderId;
    }
}
