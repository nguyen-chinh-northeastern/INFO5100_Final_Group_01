/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business.WorkQueue;

import java.util.UUID;

/**
 *
 * @author rmacc
 */
public class KitchenPrepTicketRequest extends WorkRequest {
    private String ticketId;
    private String orderId;
    private String foodItem;
    private int quantity;
    private String prepNotes;
    private CrossBorderOrderRequest sourceOrder;

    public KitchenPrepTicketRequest(CrossBorderOrderRequest sourceOrder, String prepNotes) {
        super();
        this.ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        this.sourceOrder = sourceOrder;
        if (sourceOrder != null) {
            this.orderId = sourceOrder.getOrderId();
            this.foodItem = sourceOrder.getFoodItem();
            this.quantity = sourceOrder.getQuantity();
        }
        this.prepNotes = prepNotes;
        this.setStatus(Business.PlatformConstants.TICKET_QUEUED);
        this.setMessage(prepNotes);
    }

    public String getTicketId() { return ticketId; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getFoodItem() { return foodItem; }
    public void setFoodItem(String foodItem) { this.foodItem = foodItem; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getPrepNotes() { return prepNotes; }
    public void setPrepNotes(String prepNotes) { this.prepNotes = prepNotes; }
    public CrossBorderOrderRequest getSourceOrder() { return sourceOrder; }
    public void setSourceOrder(CrossBorderOrderRequest sourceOrder) { this.sourceOrder = sourceOrder; }

    @Override
    public String toString() {
        return ticketId;
    }
}