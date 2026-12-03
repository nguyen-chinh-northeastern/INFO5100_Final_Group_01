/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Organization;

import Business.Organization.Organization.Type;
import java.util.ArrayList;

/**
 *
 * @author raunak
 * @author Chinh Nguyen (update)
 */
public class OrganizationDirectory {
    
    private ArrayList<Organization> organizationList;

    public OrganizationDirectory() {
        organizationList = new ArrayList();
    }

    public ArrayList<Organization> getOrganizationList() {
        return organizationList;
    }
    
    public Organization createOrganization(Type type) {
        if (type == null) return null;
        
        Organization organization = null;
        switch (type) {
            case Admin:
                organization = new AdminOrganization();
                break;
            case PlatformOperations:
                organization = new PlatformOperationsOrganization();
                break;
            case SupportRefund:
                organization = new SupportRefundOrganization();
                break;
            case PackingFulfillment:
                organization = new PackingFulfillmentOrganization();
                break;
            case StockInventory:
                organization = new StockInventoryOrganization();
                break;
            case CustomsClearance:
                organization = new CustomsClearanceOrganization();
                break;
            case LastMileDelivery:
                organization = new LastMileDeliveryOrganization();
                break;
            default:
                return null;
        }

        organizationList.add(organization);
        return organization;
    }
}