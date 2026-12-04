package Business.WorkQueue;

import java.util.UUID;

/**
 *
 * @author Chinh Nguyen
 */
public class CrossBorderOrderRequest extends WorkRequest {

    private String orderId;
    private String foodItem;
    private int quantity;
    private String destinationCountry;

    public CrossBorderOrderRequest(String foodItem, int quantity, String destinationCountry) {
        super();
        this.orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        this.foodItem = foodItem;
        this.quantity = quantity;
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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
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
