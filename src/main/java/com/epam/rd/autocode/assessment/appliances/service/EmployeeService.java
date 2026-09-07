package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import java.util.List;
import java.util.Optional;

public interface EmployeeService {

    Employee createEmployee(Employee employee);

    Optional<Employee> getEmployeeById(Long id);

    List<Employee> getAllEmployees();

    List<Employee> getEmployeesByDepartment(String department);

    Employee updateEmployee(Long id, Employee employeeUpdates);

    void deleteEmployee(Long id);

    Optional<Employee> authenticateEmployee(String email, String password);
}
