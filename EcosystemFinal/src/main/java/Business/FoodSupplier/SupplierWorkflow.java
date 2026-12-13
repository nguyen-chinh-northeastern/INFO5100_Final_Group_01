package Business.FoodSupplier;

import Business.Organization.StockInventoryOrganization;
import Business.PlatformConstants;
import Business.UserAccount.UserAccount;
import Business.WorkQueue.CrossBorderOrderRequest;
import Business.WorkQueue.CustomsClearanceRequest;
import Business.WorkQueue.IngredientRestockRequest;
import Business.WorkQueue.KitchenPrepTicketRequest;
import Business.WorkQueue.WorkQueue;
import Business.WorkQueue.WorkRequest;

/**
 * Business rules for Enterprise 2 (Global Snack Kitchen) work requests.
 *
 * <p>The Swing panels in {@code ui.FoodSupplier} call these methods <i>before</i>
 * they change any status. Every rule method returns {@code null} when the action
 * is allowed, or a short message that the panel shows in a {@code JOptionPane}
 * when it is not. Keeping the rules here (not in the panels) means they can be
 * unit-tested and explained in one place.</p>
 *
 * <p>Workflow this class protects:</p>
 * <pre>
 * CrossBorderOrderRequest (from WorldBite, status "Submitted")
 *   └─ Restaurant Manager: "Send Prep Ticket to Chef"   → KitchenPrepTicketRequest "Queued"
 *        └─ Head Chef: "Claim &amp; Start Prep"               → "In Preparation"
 *        └─ Head Chef: "Complete &amp; Mark Packed"           → "Prepared", order "Packed &amp; Sealed"
 *   └─ Restaurant Manager: "Pack &amp; Forward to Customs"  → CustomsClearanceRequest "Pending Review"
 *                                                          in SwiftGlobal's Customs queue
 * Head Chef: "Submit Restock Request"                   → IngredientRestockRequest "Requested"
 *   └─ Kitchen Inventory Clerk: Fulfil (issues stock) / Decline → "Fulfilled" / "Declined"
 * </pre>
 *
 * @author Lee Wang
 */
public final class SupplierWorkflow {

    /** Returned by stubs that are not implemented yet; panels show it as an INFORMATION dialog. */
    public static final String NOT_IMPLEMENTED = "This action is not implemented yet (Enterprise 2 TODO).";

    private SupplierWorkflow() {
    }

    // =====================================================================
    // Lookups (scaffolding, already implemented: reuse them in your rules)
    // =====================================================================

    /**
     * Finds the kitchen prep ticket created for an order.
     *
     * @param packingQueue the Packing &amp; Fulfillment organization's work queue (may be {@code null})
     * @param orderId      the order's ID, e.g. {@code "ORD-1A2B3"} (case-insensitive)
     * @return the first matching ticket, or {@code null} if the order has none
     */
    public static KitchenPrepTicketRequest findTicketForOrder(WorkQueue packingQueue, String orderId) {
        if (packingQueue == null || orderId == null) {
            return null;
        }
        for (WorkRequest wr : packingQueue.getWorkRequestList()) {
            if (wr instanceof KitchenPrepTicketRequest ticket && orderId.equalsIgnoreCase(ticket.getOrderId())) {
                return ticket;
            }
        }
        return null;
    }

    /**
     * Finds the customs clearance request already sent to SwiftGlobal for an order.
     *
     * @param customsQueue the Customs Clearance organization's work queue (may be {@code null})
     * @param orderId      the order's ID (case-insensitive)
     * @return the matching customs request, or {@code null} if the order was never forwarded
     */
    public static CustomsClearanceRequest findCustomsRequest(WorkQueue customsQueue, String orderId) {
        if (customsQueue == null || orderId == null) {
            return null;
        }
        for (WorkRequest wr : customsQueue.getWorkRequestList()) {
            if (wr instanceof CustomsClearanceRequest ccr && orderId.equalsIgnoreCase(ccr.getOrderId())) {
                return ccr;
            }
        }
        return null;
    }

    /**
     * Decides whether the Restaurant Manager may accept an order by sending a
     * new prep ticket to the Head Chef.
     *
     * @param order        the order selected in the Manager's "Incoming Platform Orders" table
     * @param packingQueue the Packing &amp; Fulfillment organization's work queue
     * @return {@code null} if allowed, otherwise the WARNING message to show
     */
    public static String validateNewPrepTicket(CrossBorderOrderRequest order, WorkQueue packingQueue) {
        if (order == null) {
            return "Select an order first.";
        }
        String id = order.getOrderId();
        String status = order.getStatus();
        if (PlatformConstants.ORDER_ON_HOLD.equalsIgnoreCase(status)
                || PlatformConstants.ORDER_CANCELLED.equalsIgnoreCase(status)) {
            return "Order " + id + " is " + status + " and cannot be prepped.";
        }
        if (!PlatformConstants.ORDER_SUBMITTED.equalsIgnoreCase(status)) {
            return "Order " + id + " is already '" + status + "'; only Submitted orders can get a prep ticket.";
        }
        KitchenPrepTicketRequest ticket = findTicketForOrder(packingQueue, id);
        if (ticket != null) {
            return "Order " + id + " already has prep ticket " + ticket.getTicketId() + " (" + ticket.getStatus() + ").";
        }
        return null;
    }

    /**
     * Decides whether the Head Chef may move a prep ticket to a new status.
     *
     * @param ticket       the ticket selected in the Head Chef's queue
     * @param targetStatus {@code PlatformConstants.TICKET_IN_PREP} (Claim) or {@code TICKET_PREPARED} (Complete)
     * @param chef         the logged-in Head Chef
     * @return {@code null} if allowed, otherwise the message to show
     */
    public static String validatePrepTransition(KitchenPrepTicketRequest ticket, String targetStatus, UserAccount chef) {
        if (ticket == null) {
            return "Select a prep ticket first.";
        }
        boolean starting = PlatformConstants.TICKET_IN_PREP.equalsIgnoreCase(targetStatus);
        if (!starting && !PlatformConstants.TICKET_PREPARED.equalsIgnoreCase(targetStatus)) {
            return "Unsupported ticket status: " + targetStatus;
        }
        CrossBorderOrderRequest order = ticket.getSourceOrder();
        if (order != null) {
            String status = order.getStatus();
            if (PlatformConstants.ORDER_ON_HOLD.equalsIgnoreCase(status)
                    || PlatformConstants.ORDER_CANCELLED.equalsIgnoreCase(status)) {
                return "Order " + order.getOrderId() + " is " + status + "; kitchen work is paused.";
            }
        }
        String status = ticket.getStatus();
        if (starting) {
            return PlatformConstants.TICKET_QUEUED.equalsIgnoreCase(status) ? null
                    : "Ticket " + ticket.getTicketId() + " is already '" + status + "'.";
        }
        if (PlatformConstants.TICKET_PREPARED.equalsIgnoreCase(status)) {
            return "Ticket " + ticket.getTicketId() + " is already 'Prepared'.";
        }
        if (PlatformConstants.TICKET_QUEUED.equalsIgnoreCase(status)) {
            return "Claim the ticket and start prep before marking it Prepared.";
        }
        UserAccount receiver = ticket.getReceiver();
        if (receiver != chef) {
            return "Only " + (receiver == null ? "the chef" : receiver.getUsername())
                    + " (who claimed this ticket) can complete it.";
        }
        return null;
    }

    /**
     * Decides whether the Restaurant Manager may seal an order and forward it to
     * SwiftGlobal Customs (the Enterprise 2 → Enterprise 3 hand-off).
     *
     * @param order        the order selected in the Manager's table
     * @param packingQueue the Packing &amp; Fulfillment organization's work queue
     * @param customsQueue SwiftGlobal's Customs Clearance organization's work queue
     * @param weightKg     declared package weight from the Manager's weight spinner
     * @return {@code null} if allowed, otherwise the WARNING message to show
     */
    public static String validateCustomsDispatch(CrossBorderOrderRequest order, WorkQueue packingQueue,
            WorkQueue customsQueue, double weightKg) {
        if (order == null) {
            return "Select an order to pack & ship.";
        }
        String id = order.getOrderId();
        String status = order.getStatus();
        if (PlatformConstants.ORDER_ON_HOLD.equalsIgnoreCase(status)
                || PlatformConstants.ORDER_CANCELLED.equalsIgnoreCase(status)) {
            return "Order " + id + " is " + status + " and cannot be shipped.";
        }
        if (!PlatformConstants.ORDER_SUBMITTED.equalsIgnoreCase(status)
                && !PlatformConstants.ORDER_PACKED.equalsIgnoreCase(status)) {
            return "Order " + id + " is already '" + status + "'.";
        }
        if (findCustomsRequest(customsQueue, id) != null) {
            return "Order " + id + " was already forwarded to Customs.";
        }
        KitchenPrepTicketRequest ticket = findTicketForOrder(packingQueue, id);
        if (ticket == null || !PlatformConstants.TICKET_PREPARED.equalsIgnoreCase(ticket.getStatus())) {
            return "Order " + id + " needs a Prepared kitchen ticket before customs dispatch.";
        }
        if (!(weightKg >= PlatformConstants.MIN_PACKAGE_WEIGHT_KG
                && weightKg <= PlatformConstants.MAX_PACKAGE_WEIGHT_KG)) {
            return "Package weight must be between 0.1 and 30.0 kg.";
        }
        return null;
    }

    /**
     * Issues stock for a restock request when the clerk presses "Approve &amp; Restock Kitchen".
     *
     * This method leaves the request status unchanged.
     *
     * @param request   the restock request selected by the clerk
     * @param inventory the clerk's Stock &amp; Inventory organization
     * @return {@code null} if stock was issued, otherwise an ERROR message
     */
    public static String issueStockForRestock(IngredientRestockRequest request, StockInventoryOrganization inventory) {
        if (request == null) {
            return "Select a restock request first.";
        }
        if (!PlatformConstants.RESTOCK_REQUESTED.equalsIgnoreCase(request.getStatus())) {
            return "This request has already been finalized.";
        }
        if (inventory == null) {
            return "Stock & Inventory organization not found.";
        }
        String name = request.getIngredientName();
        StockItem item = inventory.findStockItem(name);
        if (item == null) {
            return "'" + name + "' is not in the stock catalog."
                    + " Add it on the Stock & Packaging Inventory tab or decline the request.";
        }
        return item.issue(request.getQuantityRequested());
    }

    /**
     * Validates the clerk's "Add Stock Item" form.
     *
     * @param inventory    the clerk's Stock &amp; Inventory organization (may be {@code null})
     * @param name         item name typed by the clerk
     * @param category     selected category
     * @param unit         unit of measure typed by the clerk
     * @param quantity     starting on-hand quantity
     * @param reorderLevel LOW threshold
     * @return {@code null} if valid, otherwise the WARNING message to show
     */
    public static String validateNewStockItem(StockInventoryOrganization inventory, String name, String category,
            String unit, int quantity, int reorderLevel) {
        if (name == null || name.isBlank()) {
            return "Item name is required.";
        }
        if (inventory != null && inventory.findStockItem(name) != null) {
            return "'" + name.trim() + "' already exists in inventory.";
        }
        if (!java.util.Arrays.asList(PlatformConstants.STOCK_CATEGORIES).contains(category)) {
            return "Choose a category: Ingredient or Packaging.";
        }
        if (unit == null || unit.isBlank()) {
            return "Unit is required (e.g., kg, tins, boxes).";
        }
        if (quantity < 0 || reorderLevel < 0) {
            return "Quantity and reorder level cannot be negative.";
        }
        return null;
    }
}
