package cm.ndicsonlabs.apg.service;

import cm.ndicsonlabs.apg.entity.Employee;
import cm.ndicsonlabs.apg.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// =============================================
// 1. NEW: EmployeeService.java
// =============================================
@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Used by CrudUI for the grid (ordered by name for a nice UX).
     */
    public List<Employee> findAll() {
        return employeeRepository.findAllOrderedByName();
    }

    /**
     * Used by CrudUI for both ADD and UPDATE (Spring Data JPA save() handles both).
     */
    public Employee save(Employee employee) {
        return employeeRepository.save(employee);
    }

    /**
     * Used by CrudUI for DELETE.
     */
    public void delete(Employee employee) {
        employeeRepository.delete(employee);
    }

    // Optional helper if you want to expose more operations later
    public Optional<Employee> findById(Integer serialNumber) {
        return employeeRepository.findById(serialNumber);
    }
}