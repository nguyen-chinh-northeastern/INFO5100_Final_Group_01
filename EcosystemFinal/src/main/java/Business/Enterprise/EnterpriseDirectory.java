/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Enterprise;

import java.util.ArrayList;

/**
 *
 * @author MyPC1
 * @author Chinh Nguyen (update)
 */
public class EnterpriseDirectory {
    private ArrayList<Enterprise> enterpriseList;
   

    public ArrayList<Enterprise> getEnterpriseList() {
        return enterpriseList;
    }

    public void setEnterpriseList(ArrayList<Enterprise> enterpriseList) {
        this.enterpriseList = enterpriseList;
    }
    
    public EnterpriseDirectory() {
        enterpriseList = new ArrayList<Enterprise>();
    }
    
    //Create enterprise
    public Enterprise createAndAddEnterprise(String name, Enterprise.EnterpriseType type) {
        if (name == null || type == null) {
            return null;
        }
        Enterprise enterprise = null;
        switch (type) {
            case FoodOrderingPlatform:
                enterprise = new FoodOrderingPlatformEnterprise(name);
                break;
            case OverseasFoodSupplier:
                enterprise = new OverseasFoodSupplierEnterprise(name);
                break;
            case CrossBorderDeliveryCarrier:
                enterprise = new CrossBorderDeliveryCarrierEnterprise(name);
                break;
            default:
                return null;
        }
        enterpriseList.add(enterprise);
        return enterprise;
    }
}
