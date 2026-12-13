/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui.DeliveryCarrierEnterprise;

import Business.WorkQueue.LastMileDeliveryRequest;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;


/**
 *
 * @author Rachel Macaulay
 * @author Chinh Nguyen (update)
 */
public class RouteTrackerPanel extends JPanel {
    private LastMileDeliveryRequest currentRequest;
    private String customsLocation = "LAX International Customs Port";
    private String dispatchHub = "SwiftGlobal Dispatch Facility";

    public RouteTrackerPanel() {
        setPreferredSize(new Dimension(700, 145));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createTitledBorder("Live Route & Cold-Chain Transit Tracker (Select an order above)"));
    }

    public void setRequest(LastMileDeliveryRequest request) {
        this.currentRequest = request;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (currentRequest == null) {
            g2.setColor(Color.GRAY);
            g2.setFont(new Font("Tahoma", Font.ITALIC, 13));
            String msg = "Click any order row in the table above to visualize its route, transit legs, and cold-chain SLA.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2 + 5);
            return;
        }

        // Determine active stage: 0 = Customs Cleared, 1 = At Dispatch / Assigned, 2 = Out for Delivery, 3 = Delivered
        String status = currentRequest.getStatus() != null ? currentRequest.getStatus() : "";
        int stage = 1;
        if ("Out for Delivery".equalsIgnoreCase(status)) {
            stage = 2;
        } else if ("Delivered".equalsIgnoreCase(status)) {
            stage = 3;
        }

        int marginX = 90;
        int nodeY = 62;
        int x1 = marginX;
        int x2 = w / 2;
        int x3 = w - marginX;

        Color completedColor = new Color(34, 139, 34);   // Forest Green
        Color activeColor = new Color(30, 115, 190);     // Transit Blue
        Color pendingColor = new Color(190, 195, 200);   // Light Gray

        // --- Draw Connecting Route Lines ---
        g2.setStroke(new BasicStroke(4f));

        // Leg 1: Customs -> Dispatch Hub (already completed once in Dispatch/Rider queue)
        g2.setColor(completedColor);
        g2.drawLine(x1, nodeY, x2, nodeY);

        // Leg 2: Dispatch Hub -> Customer Delivery Address
        if (stage == 3) {
            g2.setColor(completedColor);
            g2.drawLine(x2, nodeY, x3, nodeY);
        } else if (stage == 2) {
            g2.setColor(activeColor);
            g2.drawLine(x2, nodeY, x3, nodeY);
        } else {
            g2.setColor(pendingColor);
            g2.drawLine(x2, nodeY, x3, nodeY);
        }

        // --- Draw Transit Time Labels Above Lines ---
        g2.setFont(new Font("Tahoma", Font.BOLD, 11));
        g2.setColor(new Color(60, 60, 60));
        String leg1Text = "Leg 1: " + currentRequest.getCustomsToHubHours() + " hrs";
        String leg2Text = "Leg 2: " + currentRequest.getHubToCustomerHours() + " hrs";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(leg1Text, (x1 + x2 - fm.stringWidth(leg1Text)) / 2, nodeY - 12);
        g2.drawString(leg2Text, (x2 + x3 - fm.stringWidth(leg2Text)) / 2, nodeY - 12);

        // --- Draw 3 Stop Nodes ---
        String activeCustomsPort = truncate(
                currentRequest.getCustomsPort() != null ? currentRequest.getCustomsPort() : customsLocation, 32);
        String activeDispatchHub = truncate(
                currentRequest.getDispatchHub() != null ? currentRequest.getDispatchHub() : dispatchHub, 32);

        drawNode(g2, x1, nodeY, completedColor, "1. Customs Port", activeCustomsPort);
        drawNode(g2, x2, nodeY, stage >= 2 ? completedColor : activeColor, "2. Dispatch Hub", activeDispatchHub);

        Color destColor = (stage == 3) ? completedColor : (stage == 2 ? activeColor : pendingColor);
        String recipient = currentRequest.getRecipientName() != null ? currentRequest.getRecipientName() : "Customer";
        String destLabel = truncate(currentRequest.getDeliveryAddress(), 32);
        drawNode(g2, x3, nodeY, destColor, "3. Destination (" + recipient + ")", destLabel);

        // --- Draw Bottom Summary Banner (Storage + Total Transit + Expiry) ---
        String orderState = (currentRequest.getSourceOrder() != null && currentRequest.getSourceOrder().getStatus() != null)
                ? currentRequest.getSourceOrder().getStatus() : "";
        boolean isHeld = Business.PlatformConstants.ORDER_ON_HOLD.equalsIgnoreCase(orderState);
        boolean isCancelled = Business.PlatformConstants.ORDER_CANCELLED.equalsIgnoreCase(orderState);
        String storage = currentRequest.getStorageRequirement() != null ? currentRequest.getStorageRequirement() : "Ambient (Dry)";
        String stateSuffix = (isHeld || isCancelled) ? "   |   ORDER " + orderState.toUpperCase() : "";
        String summary = String.format(
            "Order: %s   |   Storage: %s   |   Total Est. Transit: %.1f hrs   |   Hold Status: %s%s",
            currentRequest.getOrderId(),
            storage,
            currentRequest.getTotalTransitHours(),
            currentRequest.getExpiryStatusLabel(),
            stateSuffix
        );
        g2.setFont(new Font("Tahoma", Font.BOLD, 12));
        g2.setColor(isCancelled ? new Color(180, 30, 30) : (isHeld ? new Color(190, 110, 0) : new Color(40, 45, 55)));
        FontMetrics sfm = g2.getFontMetrics();
        g2.drawString(summary, (w - sfm.stringWidth(summary)) / 2, h - 14);
    }

    private void drawNode(Graphics2D g2, int x, int y, Color color, String title, String subtitle) {
        int r = 11;
        g2.setColor(color);
        g2.fillOval(x - r, y - r, r * 2, r * 2);
        g2.setColor(Color.WHITE);
        g2.fillOval(x - 4, y - 4, 8, 8);

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Tahoma", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, x - fm.stringWidth(title) / 2, y + 24);

        g2.setColor(new Color(90, 95, 100));
        g2.setFont(new Font("Tahoma", Font.PLAIN, 10));
        FontMetrics sfm = g2.getFontMetrics();
        g2.drawString(subtitle, x - sfm.stringWidth(subtitle) / 2, y + 38);
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 3) + "...";
    }
    
    
}
