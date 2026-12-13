package Business;

/**
 * Shared workflow statuses, action types, and catalog options for the
 * Food Ordering Platform enterprise.
 *
 * @author Chinh Nguyen
 */
public class PlatformConstants {
    
    // Predefined catalog of cross-border food items available for dispatch
    public static final String[] FOOD_ITEMS = {
        "Tokyo Matcha Snack Box",
        "Belgian Truffle Assortment",
        "Korean Spicy Ramen Variety Pack",
        "Italian Artisanal Olive Oil & Pasta Set",
        "French Macaron Cold-Pack Box",
        "Taiwanese Pineapple Cake Gift Box",
        "Spanish Iberico Tapas Selection",
        "Japanese Yuzu Citrus & Honey Jam Jar",
        "Swiss Alpine Dark Chocolate & Hazelnut Bar",
        "Vietnamese Phin Roast & Condensed Milk Coffee Kit"
    };

    // Predefined popular destination countries for cross-border food delivery
    public static final String[] DESTINATION_COUNTRIES = {
        "United States",
        "Canada",
        "Mexico",
        "United Kingdom",
        "Germany",
        "France",
        "Spain",
        "Italy",
        "Greece",
        "Portugal",
        "Switzerland",
        "Australia",
        "Singapore",
        "Japan",
        "South Korea"
    };

    // Common complaint reasons
    public static final String[] COMPLAINT_REASONS = {
        "Cold-pack insulation compromised during customs hold; items melted.",
        "Outer shipping carton crushed in transit; units damaged.",
        "Customs clearance delay caused perishable expiry before delivery.",
        "Wrong assortment shipped compared to manifest.",
        "Seal broken upon arrival at destination hub."
    };
    
    // CrossBorderOrderRequest statuses
    public static final String ORDER_SUBMITTED = "Submitted";
    public static final String ORDER_PACKED = "Packed & Sealed";
    public static final String ORDER_IN_TRANSIT = "In Transit";
    public static final String ORDER_DELIVERED = "Delivered";
    public static final String ORDER_ON_HOLD = "On Hold";
    public static final String ORDER_CANCELLED = "Cancelled";
    public static final String[] ORDER_STATUSES = {
        ORDER_SUBMITTED, ORDER_PACKED, ORDER_IN_TRANSIT, ORDER_DELIVERED
    };

    // CustomerComplaintRequest statuses
    public static final String CLAIM_LOGGED = "Logged";
    public static final String CLAIM_UNDER_REVIEW = "Under Review";
    public static final String CLAIM_APPROVED = "Refund Approved";
    public static final String CLAIM_REJECTED = "Refund Rejected";

    // OrderModificationRequest statuses
    public static final String ESC_REQUESTED = "Requested";
    public static final String ESC_IN_PROGRESS = "In Progress";
    public static final String ESC_APPLIED = "Change Applied";
    public static final String ESC_DENIED = "Change Denied";

    // Supported order modification actions for operations escalation
    public static final String[] MODIFICATION_ACTIONS = {
        "Hold Shipment",
        "Cancel Order",
        "Update Delivery Address"
    };
    
}
