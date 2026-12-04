package Business.WorkQueue;

/**
 *
 * @author Chinh Nguyen
 */
public class CustomerComplaintRequest extends WorkRequest {

    private static int counter = 1000;

    private String complaintId;
    private String orderId;
    private double refundAmount;

    public CustomerComplaintRequest(String orderId, double refundAmount, String reason) {
        super();
        this.complaintId = "CMP-" + (++counter);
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