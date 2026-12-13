package Business;

import Business.Enterprise.Enterprise;
import Business.Network.Network;
import Business.Organization.Organization;
import Business.UserAccount.UserAccount;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Headless smoke test: every seeded account's role must build a work area,
 * exactly the way MainJFrame does after login. A null panel here is the
 * login NullPointerException users would see.
 *
 * @author Lee Wang
 */
class WorkAreaSmokeTest {

    private static EcoSystem system;

    @BeforeAll
    static void seed() {
        system = ConfigureASystem.configure();
    }

    @Test
    void everySeededRoleBuildsWorkArea() {
        List<String> failures = new ArrayList<>();
        int checked = 0;

        // System level: MainJFrame passes organization = null, enterprise = null
        for (UserAccount ua : system.getUserAccountDirectory().getUserAccountList()) {
            checked++;
            check(ua, null, null, failures);
        }
        for (Network network : system.getNetworkList()) {
            for (Enterprise ent : network.getEnterpriseDirectory().getEnterpriseList()) {
                // Enterprise level (admins): organization = null
                for (UserAccount ua : ent.getUserAccountDirectory().getUserAccountList()) {
                    checked++;
                    check(ua, null, ent, failures);
                }
                // Organization level (operational roles)
                for (Organization org : ent.getOrganizationDirectory().getOrganizationList()) {
                    for (UserAccount ua : org.getUserAccountDirectory().getUserAccountList()) {
                        checked++;
                        check(ua, org, ent, failures);
                    }
                }
            }
        }

        assertTrue(checked >= 12, "expected at least 12 seeded accounts, found " + checked);
        if (!failures.isEmpty()) {
            fail("Work areas failed to build:\n" + String.join("\n", failures));
        }
    }

    private static void check(UserAccount ua, Organization org, Enterprise ent, List<String> failures) {
        assertNotNull(ua.getRole(), ua.getUsername() + " has no role");
        try {
            JPanel container = new JPanel(new CardLayout());
            JPanel workArea = ua.getRole().createWorkArea(container, ua, org, ent, system);
            if (workArea == null) {
                failures.add(ua.getUsername() + " (" + ua.getRole() + "): createWorkArea returned null");
            }
        } catch (RuntimeException ex) {
            failures.add(ua.getUsername() + " (" + ua.getRole() + "): " + ex);
        }
    }
}
