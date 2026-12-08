package Business.WorkQueue;

import java.util.UUID;

/**
 *
 * @author Chinh Nguyen
 */
public class CustomerComplaintRequest extends WorkRequest {

    private String complaintId;
    private String orderId;
    private double refundAmount;

    public CustomerComplaintRequest(String orderId, double refundAmount, String reason) {
        super();
        this.complaintId = "CMP-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        this.orderId = orderId;
        this.refundAmount = refundAmount;
        this.setStatus("Logged");
        this.setMessage(reason);
    }

    public String getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public double getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(double refundAmount) {
        this.refundAmount = refundAmount;
    }

    @Override
    public String toString() {
        return complaintId;
    }
    
}
