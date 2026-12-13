package Business.WorkQueue;

import Business.PlatformConstants;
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
    private String recipientName;
    private String deliveryAddress;

    public CrossBorderOrderRequest(String foodItem, int quantity, String destinationCountry) {
        this(foodItem, quantity, destinationCountry, "International Customer", "Central Hub Pickup");
    }
    
    public CrossBorderOrderRequest(String foodItem, int quantity, String destinationCountry,
            String recipientName, String deliveryAddress) {
        super();
        this.orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        this.foodItem = foodItem;
        this.quantity = quantity;
        this.destinationCountry = destinationCountry;
        this.recipientName = recipientName;
        this.deliveryAddress = deliveryAddress;
        this.setStatus(PlatformConstants.ORDER_SUBMITTED);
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
    
    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    @Override
    public String toString() {
        return orderId;
    }

}
