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
public class IngredientRestockRequest extends WorkRequest {
    private String restockId;
    private String ingredientName;
    private int quantityRequested;
    private String urgencyLevel;

    public IngredientRestockRequest(String ingredientName, int quantityRequested, String urgencyLevel, String notes) {
        super();
        this.restockId = "STK-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        this.ingredientName = ingredientName;
        this.quantityRequested = quantityRequested;
        this.urgencyLevel = urgencyLevel;
        this.setStatus(Business.PlatformConstants.RESTOCK_REQUESTED);
        this.setMessage(notes);
    }

    public String getRestockId() { return restockId; }
    public String getIngredientName() { return ingredientName; }
    public int getQuantityRequested() { return quantityRequested; }
    public String getUrgencyLevel() { return urgencyLevel; }

    @Override
    public String toString() { return restockId; }
}
