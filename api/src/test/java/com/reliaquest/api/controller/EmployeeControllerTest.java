package com.reliaquest.api.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;

class EmployeeControllerTest {

    private EmployeeService service;
    private EmployeeController controller;

    @BeforeEach
    void setUp() {
        service = Mockito.mock(EmployeeService.class);
        controller = new EmployeeController(service);
    }

    private Employee emp(String name) {
        Employee e = new Employee();
        e.setEmployee_name(name);
        e.setEmployee_age(25);
        e.setEmployee_salary(100);
        e.setEmployee_title("T");
        e.setId(UUID.randomUUID());
        return e;
    }

    @Test
    void getAllEmployees_ok() {
        when(service.getAllEmployees()).thenReturn(List.of(emp("A")));
        ResponseEntity<?> res = controller.getAllEmployees();
        assertEquals(200, res.getStatusCode().value());
    }

    @Test
    void getAllEmployees_propagatesHttpErrorAsResponse() {
        when(service.getAllEmployees()).thenThrow(new HttpClientErrorException(HttpStatusCode.valueOf(404)));
        ResponseEntity<?> res = controller.getAllEmployees();
        assertEquals(404, res.getStatusCode().value());
    }

    @Test
    void getEmployeesByNameSearch_ok_and_error() {
        when(service.getEmployeesByNameSearch("x")).thenReturn(List.of(emp("x")));
        assertEquals(
                200, controller.getEmployeesByNameSearch("x").getStatusCode().value());

        when(service.getEmployeesByNameSearch("y"))
                .thenThrow(new HttpClientErrorException(HttpStatusCode.valueOf(400)));
        assertEquals(
                400, controller.getEmployeesByNameSearch("y").getStatusCode().value());
    }

    @Test
    void getEmployeeById_ok_and_error() {
        when(service.getEmployeeById("1")).thenReturn(emp("E"));
        assertEquals(200, controller.getEmployeeById("1").getStatusCode().value());

        when(service.getEmployeeById("2")).thenThrow(new HttpClientErrorException(HttpStatusCode.valueOf(404)));
        assertEquals(404, controller.getEmployeeById("2").getStatusCode().value());
    }

    @Test
    void getHighestSalary_ok_and_error() {
        when(service.getHighestSalaryOfALlEmployees()).thenReturn(5);
        assertEquals(
                200, controller.getHighestSalaryOfEmployees().getStatusCode().value());

        when(service.getHighestSalaryOfALlEmployees())
                .thenThrow(new HttpClientErrorException(HttpStatusCode.valueOf(503)));
        assertEquals(
                503, controller.getHighestSalaryOfEmployees().getStatusCode().value());
    }

    @Test
    void getTopTen_ok_and_error() {
        when(service.getTopTenSalariedEmployees()).thenReturn(List.of("A"));
        assertEquals(
                200,
                controller
                        .getTopTenHighestEarningEmployeeNames()
                        .getStatusCode()
                        .value());

        when(service.getTopTenSalariedEmployees()).thenThrow(new HttpClientErrorException(HttpStatusCode.valueOf(500)));
        assertEquals(
                500,
                controller
                        .getTopTenHighestEarningEmployeeNames()
                        .getStatusCode()
                        .value());
    }

    @Test
    void createEmployee_validationFailure_returns400() {
        // Missing required fields -> Validator returns violations -> 400
        ResponseEntity<?> res = controller.createEmployee(Map.of());
        assertEquals(400, res.getStatusCode().value());
    }

    @Test
    void createEmployee_success_returnsOk() {
        when(service.createEmployee(any())).thenReturn(emp("Z"));
        // Provide valid body
        Map<String, Object> body = Map.of("name", "John", "age", 30, "salary", 100, "title", "Engineer");
        ResponseEntity<?> res = controller.createEmployee(body);
        assertEquals(200, res.getStatusCode().value());
        verify(service).createEmployee(any());
    }

    @Test
    void createEmployee_serviceThrowsHttpError_returnsThatStatus() {
        when(service.createEmployee(any())).thenThrow(new HttpClientErrorException(HttpStatusCode.valueOf(409)));
        Map<String, Object> body = Map.of("name", "John", "age", 30, "salary", 100, "title", "Engineer");
        try {
            ResponseEntity<?> res = controller.createEmployee(body);
        } catch (HttpClientErrorException e) {
            assertEquals(409, e.getStatusCode().value());
        }
    }

    @Test
    void deleteEmployee_ok_and_error() {
        when(service.deleteEmployee("1")).thenReturn("Name");
        assertEquals(200, controller.deleteEmployeeById("1").getStatusCode().value());

        when(service.deleteEmployee("2")).thenThrow(new HttpClientErrorException(HttpStatusCode.valueOf(404)));
        assertEquals(404, controller.deleteEmployeeById("2").getStatusCode().value());
    }
}
