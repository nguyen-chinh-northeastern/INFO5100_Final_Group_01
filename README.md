# INFO5100_Final_Group_01
INFO 5100 Final Project: Multi-Party Digital Ecosystem


---

## 1. Team Information

| Team Member Name | NUID | Assigned Role | Core Responsibilities |
| :--- | :--- | :--- | :--- |
| **Chinh Nguyen** | **3946343** | Enterprise 1: Food Ordering Platform | Reviews incoming customer orders, verifies destination country import rules, Dispatches orders to international food suppliers, and processes order hold or modification escalations |
| **Lee Wang** | **3947002** | Enterprise 2: Overseas Food Supplier | Accepts food orders, assigns packing tickets, seals packaged food for export, dispatches shipments to customs |
| **Rachel Macaulay** | **2082631** | Enterprise 3: Cross-Border Delivery Carrier | Verifies food import declarations and storage types, updates status based on successful clearance across the border or in event of a hold, assigns delivery to compatible DeliveryRiderProfile based on storage requirements, ensures timely assignment of a DeliveryRiderProfile to prevent spoilage, and tracks DeliveryRider performance |

---

## 2. Project Overview

The **Global Food Delivery Network** is a Java project that demonstrates the value of building an ecosystem that connects independent enterprises into a cooperative network. Food delivery applications bring value to consumers and restaurants by enabling customers to order food quickly and broadening supplier reach. While international delivery operates on a longer timescale, there is an opportunity to scale this model across national boundaries using strong software design principles. Today, when retail customers order packaged food products and snack boxes from small overseas suppliers, the ordering platform, the overseas food supplier, and the cross-border customs and delivery carriers operate in disconnected systems, leading to order delays, customs bottlenecks, and slow customer support. By applying object-oriented software engineering, the platform models distinct work request workflows, cross-border clearance rules, and role-based user permissions across three enterprises (`WorldBite App - US`, `Global Snack Kitchen - Asia/EU`, and `SwiftGlobal Logistics`):

- **Enforce Secure Access Controls:** Authenticates credentials through `UserAccountDirectory` using salted SHA-512 hashing (`PasswordUtil`), enforcing role-based authorization in `MainJFrame` so users only access their assigned work areas.
- **Maintain Architectural Modularity:** Decouples core business domain entities (`Business.*`), persistence (`DB4OUtil`), route launching (`MapRouter`), and Swing UI presentation (`ui.*`).
- **Role-Based Functionality:** Uses inheritance from `Role` and `Organization` to dynamically render role-specific work areas and workflows.
- **Core Implemented Use Cases:**
  - **Customer Order Dispatch & Fulfillment:** `OrderCoordinatorRole` dispatches `CrossBorderOrderRequest` orders to `PackingFulfillmentOrganization`, where `RestaurantManagerRole` and `HeadChefRole` coordinate `KitchenPrepTicketRequest` preparation and forward packed shipments as `CustomsClearanceRequest` records to `CustomsClearanceOrganization`.
  - **Kitchen Ingredient Replenishment:** `HeadChefRole` submits `IngredientRestockRequest` tickets to `StockInventoryOrganization`, where `KitchenInventoryClerkRole` approves or declines restocking with stock notes.
  - **Customs Clearance & Cold-Chain Last-Mile Delivery:** `CustomsOfficerRole` clears shipments into `LastMileDeliveryOrganization` as `LastMileDeliveryRequest` items with storage requirements (`Ambient (Dry)`, `Refrigerated (2-8°C)`, `Frozen (-18°C)`), hold windows (`72h`, `24h`, `12h`), and transit leg estimates for `DispatcherRole` and `DeliveryRiderRole`.
  - **Customer Refund Claim:** `CustomerSupportRole` logs `CustomerComplaintRequest` items into `SupportRefundOrganization`, and `RefundAuditorRole` claims and approves or rejects refunds with audit notes.
  - **Order Hold / Modification Escalation:** `CustomerSupportRole` escalates `OrderModificationRequest` items (`Hold Shipment`, `Cancel Order`, `Update Delivery Address`) to `PlatformOperationsOrganization`, where `OrderCoordinatorRole` applies changes and synchronizes status or address updates across active requests in the ecosystem.
- **Design Documents** (in [`docs/`](docs/)):
  - [UML Class Diagram](docs/Global%20Food%20Delivery%20Ecosystem%20-%20UML%20Class%20Diagram.pdf)
  - [High-Level Component Diagram](docs/Global%20Food%20Delivery%20Ecosystem%20-%20High%20Level%20Component%20Diagram.pdf)


---

## 3. Installation & Setup Instructions

### Prerequisites
- **JDK:** Java Development Kit 17 or higher
- **IDE:** Apache NetBeans IDE (v16+ recommended), or Maven 3.8+ on the command line

### Step-by-Step Setup
1. **Clone the repository:**
```bash
git clone https://github.com/nguyen-chinh-northeastern/INFO5100_Final_Group_01.git
```

2. **Open in NetBeans IDE:**
* Launch NetBeans -> File -> Open Project.
* Browse to the cloned directory and select the project.

3. **Clean and Build:**
* Right-click the project root in the **Projects** panel -> click **Clean and Build** (or **Run** -> **Clean and Build Project**).

4. **Run Application:**
* Click the **Run Project** button (or press **F6**).
* Command-line alternative (from the repository root):
```bash
mvn -f EcosystemFinal/pom.xml process-classes org.codehaus.mojo:exec-maven-plugin:3.1.0:exec \
  -Dexec.executable=java \
  "-Dexec.args=--add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.lang=ALL-UNNAMED -classpath %classpath ui.MainJFrame"
```

5. **Run the Unit Tests (optional):**
```bash
mvn -f EcosystemFinal/pom.xml test
```

### Contributing

This GitHub repository includes an automated Claude code review workflow that triggers when a PR is created from a branch. The AI agent comments on the PR with code review findings, improving the quality of code that reaches human reviewers and reducing human reviewer workload.

---

## 4. Authentication & Access Control

The Global Food Delivery Ecosystem (WorldBite) incorporates a hierarchical, decoupled Role-Based Access Control (RBAC) architecture across its Network (EcoSystem), Enterprise, and Organization layers.

System access requires credential validation. This is achieved through MainJFrame, which queries the UserAccountDirectory at progressive levels and utilizes salted SHA-512 password hashes stored on each UserAccount. Access is granted to each user based on their role subclass.

The utilization of the CardSequencePanel initializes the correct target panel with its required data dependencies and switches views.

Instanceof checks help ensure that sub-panels cannot be loaded without holding the correct sublass.

---

## 5. Features Implemented

### 5.1 Enterprise 1: Food Ordering Platform (Implemented by: Chinh Nguyen)

- **Order Coordinator** (`OrderCoordinatorRole` — Platform Operations):
    - Reviews incoming customer orders and verifies destination country import rules.
    - Dispatches cross-border food orders to overseas food suppliers.
    - Processes and resolves order hold or modification escalations from Customer Support.
- **Customer Support** (`CustomerSupportRole` — Support & Refunds):
    - Logs customer complaints and refund claims for late, damaged, or missing items.
    - Escalates order holds, cancellations, or delivery address updates to Platform Operations.
- **Refund Auditor** (`RefundAuditorRole` — Support & Refunds):
    - Reviews and audits customer complaint records.
    - Approves or rejects customer refund claims with audit notes.

### 5.2 Enterprise 2: Overseas Food Supplier (Global Snack Kitchen - Asia/EU) (Implemented by: Lee Wang)

UI panels in `ui.FoodSupplier` contributed by Rachel Macaulay. Business rules live in `Business.FoodSupplier.SupplierWorkflow`.

- **Restaurant Manager** (`RestaurantManagerRole` — Packing & Fulfillment):
    - Reviews incoming WorldBite orders, with the kitchen-ticket and customs status of each order and a "Selected Order" detail panel.
    - Accepts an order by sending a kitchen prep ticket (KitchenPrepTicketRequest) to the Head Chef.
    - Seals the order ("Packed & Sealed") and forwards a CustomsClearanceRequest (origin, cold-chain storage type, package weight 0.1–30 kg) to SwiftGlobal Customs.
- **Head Chef** (`HeadChefRole` — Packing & Fulfillment):
    - Claims prep tickets and completes them (Queued → In Preparation → Prepared). Kitchen work pauses when WorldBite holds or cancels the order.
    - Requests ingredients or packaging from Stock & Inventory and tracks those requests under "My Restock Requests".
- **Kitchen Inventory Clerk** (`KitchenInventoryClerkRole` — Stock & Inventory):
    - Fulfils restock requests by issuing units from stock, or declines them (Requested → Fulfilled / Declined).
    - Manages the stock & packaging catalog: adds items, receives supplier deliveries, and flags LOW items at or below their reorder level.

### 5.3 Enterprise 3: Cross-Border Delivery Carrier (SwiftGlobal Logistics) (Implemented by Rachel Macaulay)

- **Customs Officer** (`CustomsOfficerRole` — Customs Clearance):
    - Verifies food import declarations, weights, and cold-chain storage requirements.
    - Clears shipments to forward to last-mile dispatch or places packages on customs hold.
- **Logistics Dispatcher** (`DispatcherRole` — Last-Mile Delivery):
    - Assigns cleared deliveries to compatible riders (DeliveryRiderProfile) based on required storage equipment (Ambient, Refrigerated, Frozen).
    - Monitors dispatch hold windows to prevent perishable spoilage and tracks rider SLA performance.
- **Delivery Rider** (`DeliveryRiderRole` — Last-Mile Delivery):
    - Views assigned deliveries, inspects transit routes, and updates order status through doorstep completion with photo proof.
    - Self-assigns compatible unassigned deliveries when maintaining good standing (>95% completion rate and <100% average delivery time vs. estimate).

---

## 6. Usage Instructions
1. Launch `MainJFrame` and sign in with one of the demo accounts below (pressing **Enter** submits the login form).
2. To run an end-to-end cross-border order:
   - Sign in as `coordinator` and dispatch a new order on **Cross-Border Dispatch** (recipient name, delivery address, positive quantity, and **Import Rules Verified** checked).
   - Sign in as `supplier` to send a prep ticket to the kitchen (`headchef` claims and completes it, and can submit an ingredient restock request handled by `clerk`), then click **Pack & Forward to Customs** with an origin country, storage requirement and package weight.
   - Sign in as `customs` and click **Clear & Forward to Dispatch**.
   - Sign in as `dispatcher`, select the cleared shipment, and assign it to a rider matching both the destination country and required storage type.
   - Sign in as the assigned rider (`rider1`, `rider2`, or `rider3`), click **Start Delivery**, optionally attach a proof photo and doorstep note, and click **Confirm Delivered**.
3. Click **Logout** or close the application window to persist all changes to `Databank.db4o` via `DB4OUtil`.
4. **Reset to fresh demo data:** close the app, delete `EcosystemFinal/Databank.db4o` (not tracked in git), and run again. `ConfigureASystem` reseeds the network, all demo accounts, and sample requests in every workflow state. JavaFaker uses a fixed seed, so the data is the same on every machine. Do this after pulling any change to `ConfigureASystem`.


## 7. Testing Guide

### 1. Pre-Configured Demo Credentials
The system initializes demo accounts via `ConfigureASystem` (with salted SHA-512 password hashing and DB4O persistence) to test authentication, cross-enterprise work queues, and role-specific access boundaries:

| **Enterprise / Scope** | **Organization** | **Role** | **Username** | **Password** |
| :--- | :--- | :--- | :--- | :--- |
| **System Level** | Ecosystem | System Admin | `sysadmin` | `sysadmin` |
| **WorldBite App - US** | Enterprise Admin | Platform Admin | `platformadmin` | `pass123` |
| **WorldBite App - US** | Platform Operations | Order Coordinator | `coordinator` | `pass123` |
| **WorldBite App - US** | Support & Refund | Customer Support Agent | `support` | `pass123` |
| **WorldBite App - US** | Support & Refund | Refund Auditor | `auditor` | `pass123` |
| **Global Snack Kitchen - Asia/EU** | Enterprise Admin | Supplier Admin | `supplieradmin` | `pass123` |
| **Global Snack Kitchen - Asia/EU** | Packing & Fulfillment | Restaurant Manager | `supplier` | `pass123` |
| **Global Snack Kitchen - Asia/EU** | Packing & Fulfillment | Head Chef | `headchef` | `pass123` |
| **Global Snack Kitchen - Asia/EU** | Stock & Inventory | Kitchen Inventory Clerk | `clerk` | `pass123` |
| **SwiftGlobal Logistics** | Enterprise Admin | Carrier Admin | `carrieradmin` | `carrieradmin` |
| **SwiftGlobal Logistics** | Customs Clearance | Customs Officer | `customs` | `customs` |
| **SwiftGlobal Logistics** | Last-Mile Delivery | Logistics Dispatcher | `dispatcher` | `dispatcher` |
| **SwiftGlobal Logistics** | Last-Mile Delivery | Delivery Rider (United States: Ambient, Refrigerated) | `rider1` | `rider1` |
| **SwiftGlobal Logistics** | Last-Mile Delivery | Delivery Rider (Canada: Ambient, Refrigerated, Frozen) | `rider2` | `rider2` |
| **SwiftGlobal Logistics** | Last-Mile Delivery | Delivery Rider (United Kingdom: Ambient, Refrigerated, Frozen) | `rider3` | `rider3` |

---

### 2. Authentication and Roles

- **Invalid Credentials**
  - **Test Case Description:** Enter a valid username (e.g., `sysadmin`, `coordinator`, or `customs`) with an incorrect password and click **Login**.
  - **Expected Result:** System displays an `"Invalid credentials"` alert and denies access.
- **Empty Fields Validation**
  - **Test Case Description:** Leave Username or Password blank and click **Login**.
  - **Expected Result:** Validation warning prompts the user to enter both username and password.
- **Valid Credentials & Role Routing**
  - **Test Case Description:** Log in with each pre-configured role account (including `headchef`, `clerk`, and `supplieradmin`).
  - **Expected Result:** System authenticates against the salted SHA-512 hash and transitions via `CardLayout` to the corresponding role work area (`SystemAdminWorkAreaJPanel`, `OrderCoordinatorWorkAreaJPanel`, `HeadChefWorkAreaJPanel`, `KitchenInventoryClerkWorkAreaJPanel`, `CustomsOfficerWorkAreaJPanel`, etc.).
- **Session Persistence on Logout / Exit**
  - **Test Case Description:** Make a status change, click **Logout** (or close the window), and log back in.
  - **Expected Result:** `DB4OUtil` persists the updated `EcoSystem` state to `Databank.db4o`, and changes remain intact upon re-login.

---

### 3. System & Enterprise Administrative Features

- **System Admin — Manage Network / Enterprise / Enterprise Admin**
  - **Test Case Description:** Log in as `sysadmin`. Create, update, or delete a Network, Enterprise (`FoodOrderingPlatform`, `OverseasFoodSupplier`, or `CrossBorderDeliveryCarrier`), and Enterprise Admin account.
  - **Expected Result:** Changes update the tables and the Ecosystem `JTree` hierarchy automatically; duplicate/empty values and deletions of non-empty networks or enterprises are blocked.
- **Enterprise Admin — Manage Organizations, Employees & Users**
  - **Test Case Description:** Log in as `platformadmin`. Open **Manage Organization**, **Manage Employee**, and **Manage User** to add, update, or remove departments, staff, and user accounts.
  - **Expected Result:** Organization dropdowns filter strictly to types valid for that Enterprise. Duplicate organization types, duplicate employee names in the same org, duplicate usernames across the ecosystem, multiple accounts per employee, and unsafe deletions are blocked.
- **Unique IDs After Restart**
  - **Test Case Description:** Add an employee, log out, close the app, start it again, and add another employee in the same organization.
  - **Expected Result:** The new employee gets an ID higher than every existing one, so IDs never repeat after a db4o reload (Delete always removes the selected person).
- **Carrier Admin — Manage Rider Profiles & Escalated Issues**
  - **Test Case Description:** Log in as `carrieradmin` and open **Manage User**. Select a `DeliveryRiderRole` account, modify their **Service Region** or **Cold-Chain Equipment** checkboxes (`Ambient`, `Refrigerated`, `Frozen`), and click **Update Selected Rider Profile**. Also test creating/updating a rider with no equipment checked, deleting a rider with active deliveries vs. no active deliveries, and resolving an escalated dispatch issue.
  - **Expected Result:** Rider region and equipment update immediately, saving a rider with zero storage types selected is blocked, deletion is blocked if the rider has `"Assigned"` or `"Out for Delivery"` orders, and selected dispatch issues update to `"Resolved"`.

---


### 4. Food Ordering Platform Features (`WorldBite App - US`)

* **Order Coordinator — Dispatch New Cross-Border Order**
  * **Test Case Description:** Log in as `coordinator`. On the **Cross-Border Dispatch** tab, select a food item, enter a positive quantity, choose a destination country, check **Import Rules Verified**, and click **Dispatch to Supplier**.
  * **Expected Result:** A new `CrossBorderOrderRequest` (`ORD-XXXXX`) is created with status `"Submitted"` and routed to the Overseas Supplier's `PackingFulfillmentOrganization` queue. Attempting to dispatch with quantity `<= 0` or unchecked compliance triggers a validation warning.
* **Order Coordinator — Review & Resolve Support Escalations**
  * **Test Case Description:** Switch to the **Support Escalations** tab, select a `"Requested"` modification escalation, click **Assign to Me**, enter an **Ops Note**, and click **Apply Change** or **Deny Request**.
  * **Expected Result:** Status transitions to `"In Progress"`, then `"Change Applied"` or `"Change Denied"` with the Ops note appended. Attempting to finalize an unassigned or already-resolved escalation displays a warning.
* **Customer Support Agent — Log Refund Claim & Escalate Order Modification**
  * **Test Case Description:** Log in as `support`. Select an Order ID, enter a valid positive refund amount and reason, and click **Submit Refund Claim**. Switch to **Order Hold / Modifications** and submit an escalation (`Hold Shipment`, `Cancel Order`, or `Update Delivery Address`).
  * **Expected Result:** Requests appear in the support agent's tables and route to `SupportRefundOrganization` and `PlatformOperationsOrganization` respectively. Duplicate active complaints or open escalations for the same Order ID are blocked.
* **Refund Auditor — Audit & Approve/Reject Refund Claims**
  * **Test Case Description:** Log in as `auditor`, select a `"Logged"` claim, click **Assign to Me**, enter an **Audit Note**, and click **Approve Refund** or **Reject Refund**.
  * **Expected Result:** Status updates to `"Under Review"` and then `"Refund Approved"` or `"Refund Rejected"` with a resolution timestamp.
* **Platform Analytics Report**
  * **Test Case Description:** Click **View Platform Analytics** from `AdminWorkAreaJPanel`, `OrderCoordinatorWorkAreaJPanel`, `CustomerSupportWorkAreaJPanel`, or `RefundAuditorWorkAreaJPanel`.
  * **Expected Result:** Displays enterprise operational KPIs (Total Orders, Units Shipped, Delivery Completion Rate, Refund Claims, Approved Payout, Escalation Resolution Rate) alongside JFreeChart visualizations (**Top Cross-Border Destinations** bar chart and **Platform Request Lifecycle Distribution** pie chart).

### 5. Overseas Food Supplier Features (`Global Snack Kitchen - Asia/EU`)

- **Restaurant Manager — Accept Order with a Prep Ticket**
  - **Test Case Description:** Log in as `supplier`. On **Incoming Platform Orders**, select the `Submitted` order with Kitchen Ticket `None` (recipient Priya Natarajan), enter a **Prep Note**, and click **Send Prep Ticket to Chef**. Then try again on the same order, and on an order that is `In Transit`.
  - **Expected Result:** A `KitchenPrepTicketRequest` (`TKT-XXXXX`) with status `"Queued"` appears on the **Kitchen Prep Tickets** tab and in the Head Chef's queue. A second ticket for the same order, or a ticket for an order that is already packed, shipped, `On Hold` or `Cancelled`, is blocked with a warning.
- **Head Chef — Kitchen Prep Lifecycle**
  - **Test Case Description:** Log in as `headchef`. Select a `"Queued"` ticket, click **Claim & Start Prep**, then **Complete & Mark Packed**. Also try **Complete** on a `"Queued"` ticket.
  - **Expected Result:** The ticket moves `"Queued"` -> `"In Preparation"` -> `"Prepared"` and the source order becomes `"Packed & Sealed"`. Completing an unclaimed ticket is blocked. Tickets for held or cancelled orders are paused.
- **Head Chef -> Clerk — Ingredient Restock (cross-organization)**
  - **Test Case Description:** As `headchef`, open **My Restock Requests**, enter an ingredient (e.g. `Almond Flour`), a unit count and an urgency level, and click **Submit Restock Request**. Log in as `clerk`, select it, enter an optional **Stock Note**, and click **Approve & Restock Kitchen**. Also try approving `Uji Matcha Powder` × 15 (only 4 tins on hand), then **Decline (Out of Stock)** it.
  - **Expected Result:** A new `IngredientRestockRequest` (`STK-XXXXX`) routes to `StockInventoryOrganization` as `"Requested"`. Approving sets `"Fulfilled"` with the clerk's username, note and timestamp, and deducts the units on the **Stock & Packaging Inventory** tab. Insufficient or unknown stock is blocked with an error, and declining sets `"Declined"`.
- **Kitchen Inventory Clerk — Stock & Packaging Catalog**
  - **Test Case Description:** On **Stock & Packaging Inventory**, add an item (name, category, unit, quantity, reorder level), select it, and click **Receive Units**. Try a blank name or a duplicate name.
  - **Expected Result:** The item is added with a `SKU-XXXXX` ID and its on-hand quantity increases. Items at or below their reorder level show `LOW - reorder`. Invalid or duplicate input shows a validation warning.
- **Restaurant Manager — Forward to Customs (cross-enterprise)**
  - **Test Case Description:** As `supplier`, select an order whose Kitchen Ticket is `Prepared`, choose an **Origin** country, a **Storage** type (`Ambient (Dry)`, `Refrigerated (2-8°C)`, or `Frozen (-18°C)`) and a **Weight (kg)**, and click **Pack & Forward to Customs**. Repeat on the same order.
  - **Expected Result:** The order is `"Packed & Sealed"`, and a `"Pending Review"` `CustomsClearanceRequest` with the declared weight and storage type appears in `CustomsClearanceOrganization` (the `customs` queue). Forwarding the same order twice, or an order without a Prepared ticket, is blocked.

---

### 6. Cross-Border Delivery Carrier Features (`SwiftGlobal Logistics`)

- **Customs Officer — Border Inspection & Forwarding**
  - **Test Case Description:** Log in as `customs`. Select a `"Pending Review"` shipment and click **Place on Customs Hold** (entering a reason) or **Clear & Forward to Dispatch**.
  - **Expected Result:** Held shipments update to `"Held"` (syncing `"On Hold"` to the source order). Cleared shipments update to `"Cleared"` (syncing `"In Transit"` to the source order) and generate a `LastMileDeliveryRequest` (`"Ready for Dispatch"`) in `LastMileDeliveryOrganization`'s work queue, starting the cold-chain hold timer. Clearing orders that are `"On Hold"` or `"Cancelled"` is blocked.
- **Logistics Dispatcher — Rider Assignment, Cold-Chain/Region Validation & Issue Escalation**
  - **Test Case Description:** Log in as `dispatcher`. Select an unassigned order to inspect its route on the **Live Route & Cold-Chain Transit Tracker** and **View Route on Map**. Attempt to assign a rider whose **Service Region** or **Cold-Chain Equipment** does not match the package (for example, `rider1` in United States lacks `Frozen (-18°C)` equipment), then assign a compatible rider. Also test **Report Issue**.
  - **Expected Result:** Incompatible region, missing cold-chain equipment, or held/cancelled orders trigger a dialog and block assignment. Compatible assignment updates status to `"Assigned"` and adds the task to the rider's queue. Reported `DispatchIssueRequest` items (`ISS-XXXXX`) route directly to `carrieradmin`.
- **Dispatcher — Fleet Operational KPIs & Analytics**
  - **Test Case Description:** Open the **Rider Performance & Equipment** tab in `DispatcherWorkAreaJPanel`.
  - **Expected Result:** Displays fleet KPIs, rider SLA metrics (active load, completion rate, average time vs. estimate), and JFreeChart graphs (**Deliveries by Rider** bar chart and **Last-Mile Delivery Lifecycle** pie chart).
- **Delivery Rider — Doorstep Delivery, Proof Photo & Self-Assignment**
  - **Test Case Description:** Log in as `rider1` (United States), `rider2` (Canada), or `rider3` (United Kingdom). Select an assigned order, click **Start Delivery**, optionally **Upload Photo** (`.jpg`/`.png`) and enter a **Doorstep Note**, and click **Confirm Delivered**. Check the **Available Deliveries (Self-Assign)** tab.
  - **Expected Result:** Status transitions from `"Assigned"` -> `"Out for Delivery"` -> `"Delivered"` (syncing `"Delivered"` back to the source order) with photo preview and timestamps recorded. Only riders in **Good Standing** (`> 95%` completion rate and `< 100%` average delivery time vs. estimate) have **Claim & Self-Assign Delivery** enabled, and region/equipment mismatches are blocked.

---


## 8. Challenges & Solutions

* **Cross-Enterprise Workflow & Model Synchronization**
  * **Challenge:** Coordinating three distinct enterprises (`FoodOrderingPlatform`, `OverseasFoodSupplier`, and `CrossBorderDeliveryCarrier`) across separate feature branches risked work-queue mismatches, inconsistent status strings, and merge conflicts in `ConfigureASystem`.
  * **Solution:**
    * **Centralized Constants & Shared Models:** Standardized workflow statuses, action types, and catalogs in `PlatformConstants`, while extending `WorkRequest` into domain-specific subclasses (`CrossBorderOrderRequest`, `CustomerComplaintRequest`, `OrderModificationRequest`, `KitchenPrepTicketRequest`, `IngredientRestockRequest`, `CustomsClearanceRequest`, `LastMileDeliveryRequest`, and `DispatchIssueRequest`).
    * **Reproducible Seeded Data:** Used a fixed-seed `JavaFaker` instance (`new Faker(new Random(42))`) in `ConfigureASystem` so every team member tested against deterministic cross-border orders, regional hubs (`DestinationHubUtil`), cold-chain SLA windows, and rider performance histories.
* **Team Collaboration Across Schedules**
  * **Challenge:** Team members worked on different schedules across enterprise modules (`PlatformRole`, `DeliveryCarrierEnterprise`, and `AdministrativeRole`), making synchronous sessions difficult.
  * **Solution:** Divided ownership cleanly by enterprise package, aligned on shared `WorkQueue` handoff contracts early, and used asynchronous pull requests with peer code reviews before merging into `main`. Implemented automated review agent as a first pass reviewer prior to human code review.

---

## 9. Future Enhancements

- There are multiple failure cases and responses to resolution of those cases that could be fleshed out in the future, both internal to organizations, as well as coordinating aspects across organizations. Some examples include:
  - Add an embedded map view inside Swing as a fallback alongside `MapRouter`'s external browser handoff.
  - Notify downstream `CustomsClearanceOrganization` and `LastMileDeliveryOrganization` queues when an order hold is lifted so previously held shipments can resume without manual status resets.
- Let customers place and track orders directly instead of through the Order Coordinator.
- Replace the single shared db4o file with a client-server database so the three enterprises can run on separate machines.
- Have the Kitchen Inventory Clerk raise purchase orders to outside suppliers automatically when an item drops below its reorder level.
- Enforce a password-strength policy and lock accounts after repeated failed logins.

