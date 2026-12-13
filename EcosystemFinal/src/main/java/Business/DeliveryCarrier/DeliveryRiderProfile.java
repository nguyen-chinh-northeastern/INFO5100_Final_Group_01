/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business.DeliveryCarrier;

import Business.UserAccount.UserAccount;
import Business.WorkQueue.LastMileDeliveryRequest;
import Business.WorkQueue.WorkRequest;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Rachel Macaulay
 */
public class DeliveryRiderProfile {

    private UserAccount riderAccount;
    private List<String> supportedStorageTypes = new ArrayList<>();

        private String serviceRegion;

    public String getServiceRegion() {
        return serviceRegion != null && !serviceRegion.isEmpty() ? serviceRegion : "Unassigned Region";
    }

    

    public DeliveryRiderProfile(UserAccount riderAccount) {
        this.riderAccount = riderAccount;
    }

    public UserAccount getRiderAccount() {
        return riderAccount;
    }

    public List<String> getSupportedStorageTypes() {
        if (supportedStorageTypes == null) {
            supportedStorageTypes = new ArrayList<>();
        }
        return supportedStorageTypes;
    }


    public void setServiceRegion(String serviceRegion) {
        this.serviceRegion = serviceRegion;
    }

    public boolean supportsLocation(LastMileDeliveryRequest req) {
        if (req == null || serviceRegion == null || serviceRegion.trim().isEmpty()) {
            return false;
        }
        String region = serviceRegion.trim();
        if (req.getDestinationCountry() != null && !req.getDestinationCountry().isEmpty()) {
            return region.equalsIgnoreCase(req.getDestinationCountry().trim());
        }
        String address = req.getDeliveryAddress() != null ? req.getDeliveryAddress() : "";
        return address.toLowerCase().contains(region.toLowerCase());
    }
    
    public void addSupportedStorageType(String storageType) {
        if (storageType != null && !getSupportedStorageTypes().contains(storageType)) {
            getSupportedStorageTypes().add(storageType);
        }
    }

    public boolean supportsStorage(String requiredStorage) {
        if (requiredStorage == null || requiredStorage.isEmpty() || "Ambient (Dry)".equalsIgnoreCase(requiredStorage)) {
            return true; // Any rider can carry standard dry goods
        }
        return getSupportedStorageTypes().contains(requiredStorage);
    }

    public String getEquipmentSummary() {
        if (getSupportedStorageTypes().isEmpty()) {
            return "Standard (Ambient Only)";
        }
        return String.join(", ", getSupportedStorageTypes());
    }

    public int getTotalDeliveriesAssigned() {
        int total = 0;
        if (riderAccount != null && riderAccount.getWorkQueue() != null) {
            for (WorkRequest wr : riderAccount.getWorkQueue().getWorkRequestList()) {
                if (wr instanceof LastMileDeliveryRequest) {
                    total++;
                }
            }
        }
        return total;
    }

    public int getCompletedDeliveriesCount() {
        int completed = 0;
        if (riderAccount != null && riderAccount.getWorkQueue() != null) {
            for (WorkRequest wr : riderAccount.getWorkQueue().getWorkRequestList()) {
                if (wr instanceof LastMileDeliveryRequest
                        && "Delivered".equalsIgnoreCase(wr.getStatus())) {
                    completed++;
                }
            }
        }
        return completed;
    }

    public double getCompletionRatePercent() {
        int total = getTotalDeliveriesAssigned();
        if (total == 0) {
            return 0.0;
        }
        return (getCompletedDeliveriesCount() * 100.0) / total;
    }

    public double getAvgTimeVsEstimatePercent() {
        if (riderAccount == null || riderAccount.getWorkQueue() == null) {
            return -1.0;
        }
        double totalRatio = 0.0;
        int timedCount = 0;
        for (WorkRequest wr : riderAccount.getWorkQueue().getWorkRequestList()) {
            if (wr instanceof LastMileDeliveryRequest) {
                LastMileDeliveryRequest req = (LastMileDeliveryRequest) wr;
                if ("Delivered".equalsIgnoreCase(req.getStatus())) {
                    double ratio = req.getDeliveryTimeVsEstimatePercent();
                    if (ratio > 0) {
                        totalRatio += ratio;
                        timedCount++;
                    }
                }
            }
        }
        return timedCount > 0 ? (totalRatio / timedCount) : -1.0;
    }

      /**
     * Rider is in good standing if completion rate > 95% AND avg delivery time vs. estimate < 100%.
     */
    public boolean isInGoodStanding() {
        double completionRate = getCompletionRatePercent();
        double avgSpeed = getAvgTimeVsEstimatePercent();
        return completionRate > 95.0 && avgSpeed > 0.0 && avgSpeed < 100.0;
    }
    
    public void clearSupportedStorageTypes() {
        if (supportedStorageTypes != null) {
            supportedStorageTypes.clear();
        }
    }

    
  

}