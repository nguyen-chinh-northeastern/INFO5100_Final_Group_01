/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Employee;

/**
 *
 * @author raunak
 * @author Lee Wang (update)
 */
public class Employee {
    
    private String name;
    private int id;
    private static int count = 1;

    public Employee() {
        id = count;
        count++;
    }

    public int getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }

    /** Makes the next new employee's ID larger than {@code maxExistingId} (never moves backwards). */
    public static void syncCounterAbove(int maxExistingId) {
        count = Math.max(count, maxExistingId + 1);
    }
}
