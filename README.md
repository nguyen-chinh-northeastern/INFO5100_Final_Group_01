# INFO5100_Final_Group_01
INFO 5100 Final Project: Multi-Party Digital Ecosystem


---

## 1. Team Information

| Team Member Name | NUID | Assigned Role | Core Responsibilities |
| :--- | :--- | :--- | :--- |
| **Chinh Nguyen** | **3946343** | Enterprise 1: Food Ordering Platform | Reviews incoming customer orders, verifies destination country import rules, Dispatches orders to international food suppliers, and processes order hold or modification escalations |
| **Lee Wang** | **3947002** | Enterprise 2: Overseas Food Supplier | Accepts food orders, assigns packing tickets, seals packaged food for export, dispatches shipments to customs|
| **Rachel Macaulay** | **2082631** | Enterprise 3: Cross-Border Delivery Carrier | Verifies food import declarations and storage types, updates status based on successful clearance across the border or in event of a hold, assigns delivery to compatible DeliveryRiderProfile based on storage requirements, ensures timely assignment of a DeliveryRiderProfile to prevent spoilage, and tracks DeliveryRider performance |

---

## 2. Project Overview

The **Global Food Delivery Network** is a Java project that demonstrates the value of building an ecosystem that connects independent enterprises into a cooperative network. Food delivery applications bring value to consumers and restaurants by enabling customers to order food quickly and broadening supplier reach. While international delivery operates on a longer timescale, there is an opportunity to scale this model across national boundaries using strong software design principles. Today, when retail customers order packaged food products and snack boxes from small overseas suppliers, the ordering platform, the overseas food supplier, and the cross-border customs and delivery carriers operate in disconnected systems, leading to order delays, customs bottlenecks, and slow customer support. By applying object-oriented software engineering, we can create a scalable multi-enterprise platform that models distinct work request workflows, cross-border clearance rules, and role-based user permissions:

- **Enforce Secure Access Controls:** Authenticates credentials through a user account directory using salted SHA-512 hashing, enforcing role-based authorization in MainJFrame to ensure users only access their assigned work areas.
- **Maintain Architectural Modularity:** Decouples core business domain entities from authentication logic and Swing UI presentation.
- **Role-Based Functionality:** Utilizes class inheritance to dynamically render roles and their associated workflows
- **Core Implemented Use Cases:**
  - **Customer Order Dispatch:** TkTk.
  - **Customer Refund Claim:** TkTk.
  - **Order Hold / Modification Escalation:** TkTk.

---

## 3. Installation & Setup Instructions

### Prerequisites
- **JDK:** Java Development Kit 19 or higher
- **IDE:** Apache NetBeans IDE (v16+ recommended)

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

---

## 4. Authentication & Access Control

The Global Food Delivery Ecosystem (WorldBite) incorporates a hierarchical, decoupled Role-Based Access Control (RBAC) architecture across its Network (EcoSystem), Enterprise, and Organization layers.

System access requires credential validation. This is achieved through MainJFrame, which queries the UserAccountDirectory at progressive levels and utilizes salted SHA-512 password hashes stored on each UserAccount. Access is granted to each user based on their role subclass.

The utilization of the CardSequencePanel initializes the correct target panel with its required data dependencies and switches views.

Instanceof checks help ensure that sub-panels cannot be loaded without holding the correct sublass.

---

## 5. Features Implemented

### 5.1 Enterprise 1: Food Ordering Platform (Implemented by: Chinh Nguyen)

•	Order Coordinator (OrderCoordinatorRole — Platform Operations):
o	Reviews incoming customer orders and verifies destination country import rules.
o	Dispatches cross-border food orders to overseas food suppliers.
o	Processes and resolves order hold or modification escalations from Customer Support.
•	Customer Support (CustomerSupportRole — Support & Refunds):
o	Logs customer complaints and refund claims for late, damaged, or missing items.
o	Escalates order holds, cancellations, or delivery address updates to Platform Operations.
•	Refund Auditor (RefundAuditorRole — Support & Refunds):
o	Reviews and audits customer complaint records.
o	Approves or rejects customer refund claims with audit notes.

### 5.2 Enterprise 2: Overseas Food Supplier (Global Snack Kitchen - Asia/EU) (Implemented by: Lee Wang)

•	Restaurant Manager & Head Chef (RestaurantManagerRole, HeadChefRole — Packing & Fulfillment):
o	Accepts incoming cross-border food orders and assigns internal packing tickets.
o	Seals packaged food items for export and dispatches shipments to customs.
•	Kitchen Inventory Clerk (KitchenInventoryClerkRole — Stock & Inventory):
o	Tracks packaged food inventory and export shipping supplies.
o	Fulfills internal restock requests across the kitchen facility.

### 5.3 Enterprise 3: Cross-Border Delivery Carrier (SwiftGlobal Logistics) (Implemented by Rachel Macaulay)

•	Customs Officer (CustomsOfficerRole — Customs Clearance):
o	Verifies food import declarations, weights, and cold-chain storage requirements.
o	Clears shipments to forward to last-mile dispatch or places packages on customs hold.
•	Logistics Dispatcher (DispatcherRole — Last-Mile Delivery):
o	Assigns cleared deliveries to compatible riders (DeliveryRiderProfile) based on required storage equipment (Ambient, Refrigerated, Frozen).
o	Monitors dispatch hold windows to prevent perishable spoilage and tracks rider SLA performance.
•	Delivery Rider (DeliveryRiderRole — Last-Mile Delivery):
o	Views assigned deliveries, inspects transit routes, and updates order status through doorstep completion with photo proof.
o	Self-assigns compatible unassigned deliveries when maintaining good standing (>95% completion rate and <100% average delivery time vs. estimate).

---

## 6. Usage Instructions
