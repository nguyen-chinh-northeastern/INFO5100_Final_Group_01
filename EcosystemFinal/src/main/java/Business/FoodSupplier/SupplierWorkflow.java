package Business.FoodSupplier;

import Business.Organization.StockInventoryOrganization;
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

    // =====================================================================
    // TODO(Lee): rule stubs. Each Javadoc has TASK / CONTRACT / PLAN.
    // Until implemented they return null ("allowed") so the existing screens
    // keep working exactly as before.
    // Contract tests: src/test/java/Business/FoodSupplier/SupplierWorkflowContractTest.java
    // Run them with:  mvn -f EcosystemFinal/pom.xml test -Pe2-contracts
    // =====================================================================

    /**
     * Decides whether the Restaurant Manager may accept an order by sending a
     * new prep ticket to the Head Chef.
     *
     * <p><b>TASK (Lee):</b> Stop duplicate tickets and tickets for orders that are
     * already packed, shipped, held or cancelled.</p>
     *
     * <p><b>CONTRACT</b> (check in this order, return the first failure):</p>
     * <ol>
     *   <li>{@code order == null} → {@code "Select an order first."}</li>
     *   <li>order status is {@code ORDER_ON_HOLD} or {@code ORDER_CANCELLED} →
     *       {@code "Order <orderId> is <status> and cannot be prepped."}</li>
     *   <li>order status is not {@code ORDER_SUBMITTED} →
     *       {@code "Order <orderId> is already '<status>'; only Submitted orders can get a prep ticket."}</li>
     *   <li>{@link #findTicketForOrder} finds a ticket →
     *       {@code "Order <orderId> already has prep ticket <ticketId> (<ticketStatus>)."}</li>
     *   <li>otherwise → {@code null}</li>
     * </ol>
     *
     * <p><b>IMPLEMENTATION PLAN:</b> write the four {@code if} checks in order, using
     * {@code PlatformConstants} (never raw strings) and
     * {@code equalsIgnoreCase} for status comparison.</p>
     *
     * @param order        the order selected in the Manager's "Incoming Platform Orders" table
     * @param packingQueue the Packing &amp; Fulfillment organization's work queue
     * @return {@code null} if allowed, otherwise the WARNING message to show
     */
    public static String validateNewPrepTicket(CrossBorderOrderRequest order, WorkQueue packingQueue) {
        // TODO(Lee): replace this stub with the CONTRACT above.
        return null;
    }

    /**
     * Decides whether the Head Chef may move a prep ticket to a new status.
     *
     * <p><b>TASK (Lee):</b> Enforce the ticket lifecycle
     * {@code Queued → In Preparation → Prepared}, so that only the chef who claimed a
     * ticket can complete it, and pause kitchen work when the order is held or cancelled.</p>
     *
     * <p><b>CONTRACT</b> (check in this order, return the first failure):</p>
     * <ol>
     *   <li>{@code ticket == null} → {@code "Select a prep ticket first."}</li>
     *   <li>{@code targetStatus} is neither {@code TICKET_IN_PREP} nor {@code TICKET_PREPARED} →
     *       {@code "Unsupported ticket status: <targetStatus>"}</li>
     *   <li>ticket's source order is not {@code null} and its status is {@code ORDER_ON_HOLD}
     *       or {@code ORDER_CANCELLED} → {@code "Order <orderId> is <status>; kitchen work is paused."}</li>
     *   <li>target {@code TICKET_IN_PREP} and ticket status is not {@code TICKET_QUEUED} →
     *       {@code "Ticket <ticketId> is already '<status>'."}</li>
     *   <li>target {@code TICKET_PREPARED} and ticket status is {@code TICKET_PREPARED} →
     *       {@code "Ticket <ticketId> is already 'Prepared'."}</li>
     *   <li>target {@code TICKET_PREPARED} and ticket status is {@code TICKET_QUEUED} →
     *       {@code "Claim the ticket and start prep before marking it Prepared."}</li>
     *   <li>target {@code TICKET_PREPARED} and {@code ticket.getReceiver() != chef} →
     *       {@code "Only <receiverUsername> (who claimed this ticket) can complete it."}
     *       (if the ticket has no receiver, use {@code "the chef"} as the name)</li>
     *   <li>otherwise → {@code null}</li>
     * </ol>
     *
     * <p><b>IMPLEMENTATION PLAN:</b> guard nulls and the target first, then the
     * order pause, then one block per target status. Compare accounts with
     * {@code ==} (same object, the way the rest of the project does).</p>
     *
     * @param ticket       the ticket selected in the Head Chef's queue
     * @param targetStatus {@code PlatformConstants.TICKET_IN_PREP} (Claim) or {@code TICKET_PREPARED} (Complete)
     * @param chef         the logged-in Head Chef
     * @return {@code null} if allowed, otherwise the message to show
     */
    public static String validatePrepTransition(KitchenPrepTicketRequest ticket, String targetStatus, UserAccount chef) {
        // TODO(Lee): replace this stub with the CONTRACT above.
        return null;
    }

    /**
     * Decides whether the Restaurant Manager may seal an order and forward it to
     * SwiftGlobal Customs (the Enterprise 2 → Enterprise 3 hand-off).
     *
     * <p><b>TASK (Lee):</b> Only forward orders the kitchen has finished, never
     * forward the same order twice, and validate the declared package weight.</p>
     *
     * <p><b>CONTRACT</b> (check in this order, return the first failure):</p>
     * <ol>
     *   <li>{@code order == null} → {@code "Select an order to pack & ship."}</li>
     *   <li>order status is {@code ORDER_ON_HOLD} or {@code ORDER_CANCELLED} →
     *       {@code "Order <orderId> is <status> and cannot be shipped."}</li>
     *   <li>order status is neither {@code ORDER_SUBMITTED} nor {@code ORDER_PACKED} →
     *       {@code "Order <orderId> is already '<status>'."}</li>
     *   <li>{@link #findTicketForOrder} is {@code null} or its status is not {@code TICKET_PREPARED} →
     *       {@code "Order <orderId> needs a Prepared kitchen ticket before customs dispatch."}</li>
     *   <li>{@link #findCustomsRequest} is not {@code null} →
     *       {@code "Order <orderId> was already forwarded to Customs."}</li>
     *   <li>{@code weightKg < MIN_PACKAGE_WEIGHT_KG} or {@code > MAX_PACKAGE_WEIGHT_KG} →
     *       {@code "Package weight must be between 0.1 and 30.0 kg."}</li>
     *   <li>otherwise → {@code null}</li>
     * </ol>
     *
     * <p><b>IMPLEMENTATION PLAN:</b> six guards in order. Reuse the two lookup
     * methods above and the weight constants in {@code PlatformConstants}.</p>
     *
     * @param order        the order selected in the Manager's table
     * @param packingQueue the Packing &amp; Fulfillment organization's work queue
     * @param customsQueue SwiftGlobal's Customs Clearance organization's work queue
     * @param weightKg     declared package weight from the Manager's weight spinner
     * @return {@code null} if allowed, otherwise the WARNING message to show
     */
    public static String validateCustomsDispatch(CrossBorderOrderRequest order, WorkQueue packingQueue,
            WorkQueue customsQueue, double weightKg) {
        // TODO(Lee): replace this stub with the CONTRACT above.
        return null;
    }

    /**
     * Issues stock for a restock request when the clerk presses "Approve &amp; Restock Kitchen".
     *
     * <p><b>TASK (Lee):</b> Fulfilling a restock must take the units out of inventory,
     * and must fail (so the clerk declines instead) when the item is unknown or short.</p>
     *
     * <p><b>CONTRACT</b> (check in this order, return the first failure):</p>
     * <ol>
     *   <li>{@code request == null} → {@code "Select a restock request first."}</li>
     *   <li>request status is not {@code RESTOCK_REQUESTED} → {@code "This request has already been finalized."}</li>
     *   <li>{@code inventory == null} → {@code "Stock & Inventory organization not found."}</li>
     *   <li>{@code inventory.findStockItem(request.getIngredientName())} is {@code null} →
     *       {@code "'<ingredientName>' is not in the stock catalog. Add it on the Stock & Packaging Inventory tab or decline the request."}</li>
     *   <li>otherwise → return {@code item.issue(request.getQuantityRequested())}
     *       ({@code null} on success; the insufficient-stock message otherwise).</li>
     * </ol>
     * <p>This method does <b>not</b> change the request's status. The panel sets
     * {@code RESTOCK_FULFILLED} only after this returns {@code null}.</p>
     *
     * <p><b>IMPLEMENTATION PLAN:</b> three guards, one lookup, then delegate to
     * {@link StockItem#issue(int)} (implement that first).</p>
     *
     * @param request   the restock request selected by the clerk
     * @param inventory the clerk's Stock &amp; Inventory organization
     * @return {@code null} if stock was issued, otherwise an ERROR message
     */
    public static String issueStockForRestock(IngredientRestockRequest request, StockInventoryOrganization inventory) {
        // TODO(Lee): replace this stub with the CONTRACT above.
        return null;
    }

    /**
     * Validates the clerk's "Add Stock Item" form.
     *
     * <p><b>TASK (Lee):</b> Form validation for new inventory lines (rubric: names and
     * non-negative/positive numbers).</p>
     *
     * <p><b>CONTRACT</b> (check in this order, return the first failure):</p>
     * <ol>
     *   <li>{@code name} is {@code null} or blank → {@code "Item name is required."}</li>
     *   <li>{@code inventory != null} and {@code inventory.findStockItem(name)} is not {@code null} →
     *       {@code "'<name trimmed>' already exists in inventory."}</li>
     *   <li>{@code category} is not one of {@code PlatformConstants.STOCK_CATEGORIES} →
     *       {@code "Choose a category: Ingredient or Packaging."}</li>
     *   <li>{@code unit} is {@code null} or blank → {@code "Unit is required (e.g., kg, tins, boxes)."}</li>
     *   <li>{@code quantity < 0} or {@code reorderLevel < 0} →
     *       {@code "Quantity and reorder level cannot be negative."}</li>
     *   <li>otherwise → {@code null}</li>
     * </ol>
     *
     * <p><b>IMPLEMENTATION PLAN:</b> five guards in order. Use
     * {@code Arrays.asList(PlatformConstants.STOCK_CATEGORIES).contains(category)}.</p>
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
        // TODO(Lee): replace this stub with the CONTRACT above.
        return null;
    }
}
