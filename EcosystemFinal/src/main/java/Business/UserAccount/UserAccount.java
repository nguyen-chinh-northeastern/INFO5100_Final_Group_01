/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.UserAccount;

import Business.Employee.Employee;
import Business.Role.Role;
import Business.WorkQueue.WorkQueue;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author raunak
 * @author Chinh Nguyen (update)
 */
public class UserAccount {
    
    private String username;
    private String password;
    private Employee employee;
    private Role role;
    private WorkQueue workQueue;
    private List<String> supportedStorageTypes = new ArrayList<>();

    public UserAccount() {
        workQueue = new WorkQueue();
    }
    
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public List<String> getSupportedStorageTypes() {
        if(supportedStorageTypes == null){
            supportedStorageTypes = new ArrayList<>();
        }
        return supportedStorageTypes;
    }

    public void setSupportedStorageTypes(List<String> supportedStorageTypes) {
        this.supportedStorageTypes = supportedStorageTypes;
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

    /**
     * Hashes the given plaintext password using PasswordUtil
     * and stores the resulting salted SHA-512 credential on this account.
     */
    public void setPassword(String password) {
        this.password = PasswordUtil.hashPassword(password);
    }

    public Role getRole() {
        return role;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Employee getEmployee() {
        return employee;
    }

    public WorkQueue getWorkQueue() {
        return workQueue;
    }

    @Override
    public String toString() {
        return username;
    }
    
}