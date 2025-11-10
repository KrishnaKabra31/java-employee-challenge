package com.reliaquest.api.controller;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeCreationRequest;
import com.reliaquest.api.service.EmployeeService;
import com.reliaquest.api.util.Validator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;

@Slf4j
@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController implements IEmployeeController<Employee, Object> {

    private final EmployeeService employeeService;

    @Override
    public ResponseEntity getAllEmployees() {
        try {
            return ResponseEntity.ok().body(employeeService.getAllEmployees());
        } catch (HttpClientErrorException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @Override
    public ResponseEntity getEmployeesByNameSearch(String searchString) {
        try {
            return ResponseEntity.ok().body(employeeService.getEmployeesByNameSearch(searchString));
        } catch (HttpClientErrorException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @Override
    public ResponseEntity getEmployeeById(String id) {
        try {
            Employee employee = employeeService.getEmployeeById(id);
            return ResponseEntity.ok().body(employee);
        } catch (HttpClientErrorException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @Override
    public ResponseEntity getHighestSalaryOfEmployees() {
        try {
            return ResponseEntity.ok().body(employeeService.getHighestSalaryOfALlEmployees());
        } catch (HttpClientErrorException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @Override
    public ResponseEntity getTopTenHighestEarningEmployeeNames() {
        try {
            return ResponseEntity.ok().body(employeeService.getTopTenSalariedEmployees());
        } catch (HttpClientErrorException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @Override
    public ResponseEntity createEmployee(Object employeeRequest) {
        try {
            Validator<EmployeeCreationRequest> validator = new Validator<>();
            Map<String, List<String>> violations = validator.validate(employeeRequest, EmployeeCreationRequest.class);
            if (Objects.nonNull(violations)) {
                return ResponseEntity.badRequest().body((violations));
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (HttpClientErrorException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
        return ResponseEntity.ok().body(employeeService.createEmployee(employeeRequest));
    }

    @Override
    public ResponseEntity deleteEmployeeById(String id) {
        try {
            return ResponseEntity.ok().body(employeeService.deleteEmployee(id));
        } catch (HttpClientErrorException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }
}
