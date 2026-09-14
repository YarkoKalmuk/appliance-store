package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    
    public EmployeeServiceImpl(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public Employee createEmployee(Employee employee) {
        if (employee.getPassword() != null && !employee.getPassword().trim().isEmpty()) {
            employee.setPassword(passwordEncoder.encode(employee.getPassword().trim()));
        }
        return employeeRepository.save(employee);
    }
    
    @Override
    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }
    
    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }
    
    @Override
    public List<Employee> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartment(department);
    }
    
    @Override
    public Employee updateEmployee(Long id, Employee employeeUpdates) {
        return employeeRepository.findById(id)
                .map(employee -> {
                    if (employeeUpdates.getName() != null) {
                        employee.setName(employeeUpdates.getName());
                    }
                    if (employeeUpdates.getEmail() != null) {
                        employee.setEmail(employeeUpdates.getEmail());
                    }
                    if (employeeUpdates.getPassword() != null) {
                        String rawPassword = employeeUpdates.getPassword().trim();
                        if (!rawPassword.isEmpty()) {
                            employee.setPassword(passwordEncoder.encode(rawPassword));
                        }
                    }
                    if (employeeUpdates.getDepartment() != null) {
                        employee.setDepartment(employeeUpdates.getDepartment());
                    }
                    return employeeRepository.save(employee);
                })
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
    }
    
    @Override
    public void deleteEmployee(Long id) {
        employeeRepository.deleteById(id);
    }
    
    @Override
    public Optional<Employee> authenticateEmployee(String email, String password) {
        return employeeRepository.findByEmailAndPassword(email, password);
    }
}
