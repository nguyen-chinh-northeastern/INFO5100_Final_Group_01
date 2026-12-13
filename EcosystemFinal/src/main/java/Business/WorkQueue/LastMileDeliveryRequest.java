package Business.WorkQueue;

import java.awt.Image;
import java.util.Date;
import javax.swing.ImageIcon;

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

    private String customsPort;
    private String dispatchHub;
    
    private Date outForDeliveryTime;

    private byte[] deliveryPhotoBytes;
    
    private String destinationCountry;

    private CrossBorderOrderRequest sourceOrder;

    public CrossBorderOrderRequest getSourceOrder() {
        return sourceOrder;
    }

    public void setSourceOrder(CrossBorderOrderRequest sourceOrder) {
        this.sourceOrder = sourceOrder;
    }
    
    public String getDestinationCountry() {
        return destinationCountry;
    }

    public void setDestinationCountry(String destinationCountry) {
        this.destinationCountry = destinationCountry;
    }


    public byte[] getDeliveryPhotoBytes() {
        return deliveryPhotoBytes;
    }

    public void setDeliveryPhotoBytes(byte[] deliveryPhotoBytes) {
        this.deliveryPhotoBytes = deliveryPhotoBytes;
    }

    public Date getOutForDeliveryTime() {
        return outForDeliveryTime;
    }

    public void setOutForDeliveryTime(Date outForDeliveryTime) {
        this.outForDeliveryTime = outForDeliveryTime;
    }

    public ImageIcon getDeliveryPhoto() {
        if (deliveryPhotoBytes == null || deliveryPhotoBytes.length == 0) {
            return null;
        }
        ImageIcon raw = new ImageIcon(deliveryPhotoBytes);
        Image scaled = raw.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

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

    public double getActualLastMileHours() {
        if (outForDeliveryTime == null || getResolveDate() == null) {
            return -1.0;
        }
        long diffMillis = getResolveDate().getTime() - outForDeliveryTime.getTime();
        double hours = Math.max(0.1, diffMillis / (1000.0 * 60.0 * 60.0));
        return Math.round(hours * 100.0) / 100.0;
    }

    public double getDeliveryTimeVsEstimatePercent() {
        double actual = getActualLastMileHours();
        if (actual < 0 || hubToCustomerHours <= 0) {
            return -1.0;
        }
        return Math.round((actual / hubToCustomerHours) * 1000.0) / 10.0;
    }
    
    public String getCustomsPort() {
        return customsPort != null ? customsPort : "LAX International Cargo Terminal, Los Angeles, CA";
    }

    public void setCustomsPort(String customsPort) {
        this.customsPort = customsPort;
    }

    public String getDispatchHub() {
        return dispatchHub != null ? dispatchHub : "SwiftGlobal Logistics Hub, Downtown Los Angeles, CA";
    }

    public void setDispatchHub(String dispatchHub) {
        this.dispatchHub = dispatchHub;
    }

    @Override
    public String toString() {
        return orderId != null ? orderId : super.toString();
    }
}
