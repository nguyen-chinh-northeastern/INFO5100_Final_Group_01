package Business.WorkQueue;

/**
 *
 * @author Group 01
 */
public class CustomsClearanceRequest extends WorkRequest {

    private String orderId;
    private String itemDescription;
    private String originCountry;
    private String destinationCountry;
    private double packageWeightKg;
    private String recipientName;
    private String deliveryAddress;

    // Cold-Chain, Hold Expiry & Transit SLA Metadata
    private String storageRequirement; // e.g., "Ambient (Dry)", "Refrigerated (2-8°C)", "Frozen (-18°C)"
    private int maxHoldHours;          // Max hours package can stay at dispatch facility before expiry
    private double customsToHubHours;  // Estimated transit time from Customs to Dispatch Facility
    private double hubToCustomerHours; // Estimated transit time from Dispatch Facility to Customer

    // Destination
    private String customsPort;
    private String dispatchHub;
    
    // Coordinate requests
    private CrossBorderOrderRequest sourceOrder;
    
    
    
    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public CrossBorderOrderRequest getSourceOrder() {
    return sourceOrder;
    }
    
    public void setSourceOrder(CrossBorderOrderRequest sourceOrder) {
    this.sourceOrder = sourceOrder;
    }
    
    public String getItemDescription() {
        return itemDescription;
    }

    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }

    public String getOriginCountry() {
        return originCountry;
    }

    public void setOriginCountry(String originCountry) {
        this.originCountry = originCountry;
    }

    public String getDestinationCountry() {
        return destinationCountry;
    }

    public void setDestinationCountry(String destinationCountry) {
        this.destinationCountry = destinationCountry;
    }

    public double getPackageWeightKg() {
        return packageWeightKg;
    }

    public void setPackageWeightKg(double packageWeightKg) {
        this.packageWeightKg = packageWeightKg;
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