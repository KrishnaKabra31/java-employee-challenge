package com.reliaquest.api.service;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.ServerResponse;
import com.reliaquest.api.repository.EmployeeRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Slf4j
@Service
public class EmployeeService {

    @Autowired
    EmployeeRepository employeeRepository;

    public List<Employee> getAllEmployees() {
        ResponseEntity<ServerResponse<List<Employee>>> response = employeeRepository.getAllEmployees();
        return Objects.requireNonNull(response.getBody()).getData();
    }

    public List<Employee> getEmployeesByNameSearch(String searchValue) {
        ResponseEntity<ServerResponse<List<Employee>>> response = employeeRepository.getAllEmployees();
        return Objects.requireNonNull(response.getBody()).getData().parallelStream()
                .filter(employee -> employee.getEmployee_name().toLowerCase().contains(searchValue.toLowerCase()))
                .toList();
    }

    public Employee getEmployeeById(String id) {
        ResponseEntity<ServerResponse<Employee>> response = employeeRepository.getEmployeeById(id);
        return Objects.requireNonNull(response.getBody()).getData();
    }

    public Integer getHighestSalaryOfALlEmployees() {
        List<Employee> allEmployees = getAllEmployees();
        Optional<Employee> employeeWithHighestSalary =
                allEmployees.parallelStream().max(Comparator.comparing(Employee::getEmployee_salary));
        return employeeWithHighestSalary.map(Employee::getEmployee_salary).orElse(null);
    }

    public List<String> getTopTenSalariedEmployees() {
        List<Employee> allEmployees = getAllEmployees();
        return allEmployees.parallelStream()
                .sorted(Comparator.comparing(Employee::getEmployee_salary))
                .map(Employee::getEmployee_name)
                .toList()
                .subList(0, 10);
    }

    public Employee createEmployee(Object employee) {
        return Objects.requireNonNull(
                        employeeRepository.createEmployee(employee).getBody())
                .getData();
    }

    public String deleteEmployee(String id) {
        Employee employee;
        try {
            employee = getEmployeeById(id);
        } catch (HttpClientErrorException e) {
            log.error(
                    "Could not fetch employee with id {} for deletion, failed for status code: {} ",
                    id,
                    e.getStatusCode());
            throw e;
        }
        ResponseEntity<ServerResponse<Boolean>> response =
                employeeRepository.deleteEmployee(employee.getEmployee_name());
        log.info(
                "Deletion status: {}",
                Objects.requireNonNull(response.getBody()).getData());
        return employee.getEmployee_name();
    }
}
