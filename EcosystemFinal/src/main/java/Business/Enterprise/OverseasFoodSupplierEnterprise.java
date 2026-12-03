package Business.Enterprise;

import Business.Role.Role;
import java.util.ArrayList;

/**
 *
 * @author Chinh Nguyen
 */
public class OverseasFoodSupplierEnterprise extends Enterprise {

    public OverseasFoodSupplierEnterprise(String name) {
        super(name,EnterpriseType.OverseasFoodSupplier);
    }
    
    @Override
    public ArrayList<Role> getSupportedRole() {
        return null;
    }

}
