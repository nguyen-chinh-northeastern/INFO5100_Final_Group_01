package Business.WorkQueue;

import java.util.UUID;

/**
 *
 * @author Chinh Nguyen
 */
public class OrderModificationRequest extends WorkRequest {

    private String modId;
    private String orderId;
    private String actionType; // e.g., "Cancel Order", "Hold Shipment", "Update Address"

    public OrderModificationRequest(String orderId, String actionType, String details) {
        super();
        this.modId = "MOD-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        this.orderId = orderId;
        this.actionType = actionType;
        this.setStatus("Requested");
        this.setMessage(details);
    }

    public String getModId() {
        return modId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    @Override
    public String toString() {
        return modId;
    }
    
}
