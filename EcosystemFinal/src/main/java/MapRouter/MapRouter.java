/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MapRouter;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.swing.JOptionPane;

/**
 *
 * @author Rachel Macaulay
 */
public class MapRouter {

    // Opens a multi-stop route: Customs Port -> Dispatch Hub -> Customer Delivery Address
    public static void openDeliveryRoute(String customsLocation, String dispatchHub, String deliveryAddress) {
        try {
            String origin = URLEncoder.encode(customsLocation, StandardCharsets.UTF_8);
            String waypoint = URLEncoder.encode(dispatchHub, StandardCharsets.UTF_8);
            String destination = URLEncoder.encode(deliveryAddress, StandardCharsets.UTF_8);

            String url = "https://google.com"
                    + "/maps/dir/?api=1&origin=" + origin
                    + "&waypoints=" + waypoint
                    + "&destination=" + destination
                    + "&travelmode=driving";

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                JOptionPane.showMessageDialog(null, "Desktop browser is not supported on this OS.\nURL: " + url);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Unable to open map route: " + ex.getMessage(), "Map Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
