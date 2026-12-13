/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Role;

import Business.EcoSystem;
import Business.Enterprise.Enterprise;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import javax.swing.JPanel;

/**
 *
 * @author raunak
 * @author Rachel Macaulay (update)
 */
public abstract class Role {
    
    public enum RoleType {
        // Revised from previous code to match current system roles
        Admin("Admin"),
        OrderCoordinator("Order Coordinator"),
        CustomerSupport("Customer Support Agent"),
        RefundAuditor("Refund Auditor"),
        RestaurantManager("Restaurant Manager"),
        HeadChef("Head Chef"),
        KitchenInventoryClerk("Kitchen Inventory Clerk"),
        CustomsOfficer("Customs Officer"),
        Dispatcher("Logistics Dispatcher"),
        DeliveryRider("Delivery Rider");
        
        
        private String value;
        
        private RoleType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        @Override
        public String toString() {
            return value;
        }
    }
    
    public abstract JPanel createWorkArea(JPanel userProcessContainer, 
            UserAccount account, 
            Organization organization, 
            Enterprise enterprise, 
            EcoSystem business);

    @Override
    public String toString() {
        return this.getClass().getName();
    }
    
}
