package Business.WorkQueue;

import java.util.Date;

/**
 *
 * @author Group 01
 */
public class LastMileDeliveryRequest extends WorkRequest {

    private String orderId;
    private String recipientName;
    private String deliveryAddress;
    private String deliveryNotes;

    // Cold-Chain, Hold Expiry & Transit SLA Tracking
    private String storageRequirement;   // e.g., "Ambient (Dry)", "Refrigerated (2-8°C)", "Frozen (-18°C)"
    private int maxHoldHours;            // Maximum hours package can be held at dispatch facility
    private Date dispatchArrivalTime;    // Timestamp when package arrived at dispatch facility
    private double customsToHubHours;    // Transit leg 1: Customs -> Dispatch Facility
    private double hubToCustomerHours;   // Transit leg 2: Dispatch Facility -> Delivery Address

    // Calculates total estimated transit hours across both legs
    public double getTotalTransitHours() {
        return Math.round((customsToHubHours + hubToCustomerHours) * 10.0) / 10.0;
    }

    // Calculates remaining hours before expiry at the dispatch facility
    public long getRemainingHoldHours() {
        if (dispatchArrivalTime == null || maxHoldHours <= 0) {
            return maxHoldHours;
        }
        long elapsedMillis = System.currentTimeMillis() - dispatchArrivalTime.getTime();
        long elapsedHours = elapsedMillis / (1000 * 60 * 60);
        return maxHoldHours - elapsedHours;
    }

    // Returns a formatted status label for the Dispatcher and Rider tables
    public String getExpiryStatusLabel() {
        if ("Delivered".equalsIgnoreCase(getStatus())) {
            return "Completed";
        }
        if (maxHoldHours <= 0) {
            return "No Expiry";
        }
        long remaining = getRemainingHoldHours();
        if (remaining <= 0) {
            return "EXPIRED (" + Math.abs(remaining) + "h over)";
        } else if (remaining <= 6) {
            return "URGENT (" + remaining + "h left)";
        }
        return remaining + "h remaining";
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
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

    public String getDeliveryNotes() {
        return deliveryNotes;
    }

    public void setDeliveryNotes(String deliveryNotes) {
        this.deliveryNotes = deliveryNotes;
    }

    public String getStorageRequirement() {
        return storageRequirement;
    }

    public void setStorageRequirement(String storageRequirement) {
        this.storageRequirement = storageRequirement;
    }

    public int getMaxHoldHours() {
        return maxHoldHours;
    }

    public void setMaxHoldHours(int maxHoldHours) {
        this.maxHoldHours = maxHoldHours;
    }

    public Date getDispatchArrivalTime() {
        return dispatchArrivalTime;
    }

    public void setDispatchArrivalTime(Date dispatchArrivalTime) {
        this.dispatchArrivalTime = dispatchArrivalTime;
    }

    public double getCustomsToHubHours() {
        return customsToHubHours;
    }

    public void setCustomsToHubHours(double customsToHubHours) {
        this.customsToHubHours = customsToHubHours;
    }

    public double getHubToCustomerHours() {
        return hubToCustomerHours;
    }

    public void setHubToCustomerHours(double hubToCustomerHours) {
        this.hubToCustomerHours = hubToCustomerHours;
    }

    @Override
    public String toString() {
        return orderId != null ? orderId : super.toString();
    }
}