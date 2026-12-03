package Business.Enterprise;

import Business.Role.Role;
import java.util.ArrayList;

/**
 *
 * @author Chinh Nguyen
 */
public class FoodOrderingPlatformEnterprise extends Enterprise {
    
    public FoodOrderingPlatformEnterprise(String name){
        super(name,EnterpriseType.FoodOrderingPlatform);
    }
    
    @Override
    public ArrayList<Role> getSupportedRole() {
        return null;
    }
    
}
