/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business.WorkQueue;

import java.util.UUID;

/**
 *
 * @author Rachel Macaulay
 */
public class DispatchIssueRequest extends WorkRequest {

    private String issueId;
    private String orderId;
    private String issueType; // e.g., "No Regional Rider", "Cold-Chain Equipment Shortage", "Package Expired"

    public DispatchIssueRequest(String orderId, String issueType, String details) {
        super();
        this.issueId = "ISS-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        this.orderId = orderId;
        this.issueType = issueType;
        this.setStatus("Open");
        this.setMessage(details);
    }

    public String getIssueId() {
        return issueId;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getIssueType() {
        return issueType;
    }

    @Override
    public String toString() {
        return issueId;
    }
}
