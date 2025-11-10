package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.ServerResponse;
import com.reliaquest.api.repository.EmployeeRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;

class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeService service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    private Employee emp(String name, int salary) {
        Employee e = new Employee();
        e.setEmployee_name(name);
        e.setEmployee_salary(salary);
        e.setEmployee_age(30);
        e.setEmployee_title("T");
        e.setId(UUID.randomUUID());
        return e;
    }

    @Test
    void getAllEmployees_returnsData() {
        List<Employee> list = List.of(emp("A", 10), emp("B", 20));
        ServerResponse<List<Employee>> resp = ServerResponse.<List<Employee>>builder()
                .data(list)
                .status("success")
                .build();
        when(repository.getAllEmployees()).thenReturn(ResponseEntity.ok(resp));

        List<Employee> out = service.getAllEmployees();
        assertEquals(2, out.size());
        verify(repository, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearch_filtersCaseInsensitive() {
        List<Employee> list = List.of(emp("Alice", 10), emp("bob", 20), emp("ALISON", 30));
        ServerResponse<List<Employee>> resp = ServerResponse.<List<Employee>>builder()
                .data(list)
                .status("success")
                .build();
        when(repository.getAllEmployees()).thenReturn(ResponseEntity.ok(resp));

        List<Employee> out = service.getEmployeesByNameSearch("ali");
        assertEquals(2, out.size());
        assertTrue(out.stream().allMatch(e -> e.getEmployee_name().toLowerCase().contains("ali")));
    }

    @Test
    void getEmployeeById_returnsEmployee() {
        Employee e = emp("X", 100);
        ServerResponse<Employee> resp =
                ServerResponse.<Employee>builder().data(e).status("success").build();
        when(repository.getEmployeeById("1")).thenReturn(ResponseEntity.ok(resp));

        Employee out = service.getEmployeeById("1");
        assertEquals("X", out.getEmployee_name());
    }

    @Test
    void getHighestSalaryOfALlEmployees_returnsHighestOrNull() {
        // with employees
        List<Employee> list = List.of(emp("A", 10), emp("B", 50), emp("C", 20));
        ServerResponse<List<Employee>> resp = ServerResponse.<List<Employee>>builder()
                .data(list)
                .status("success")
                .build();
        when(repository.getAllEmployees()).thenReturn(ResponseEntity.ok(resp));
        assertEquals(50, service.getHighestSalaryOfALlEmployees());

        // with empty list
        ServerResponse<List<Employee>> emptyResp = ServerResponse.<List<Employee>>builder()
                .data(new ArrayList<>())
                .status("success")
                .build();
        when(repository.getAllEmployees()).thenReturn(ResponseEntity.ok(emptyResp));
        assertNull(service.getHighestSalaryOfALlEmployees());
    }

    @Test
    void getTopTenSalariedEmployees_returnsFirstTenSortedAscendingBySalary() {
        // Note: current implementation sorts ascending and returns subList(0,10)
        List<Employee> list = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            list.add(emp("E" + i, i));
        }
        ServerResponse<List<Employee>> resp = ServerResponse.<List<Employee>>builder()
                .data(list)
                .status("success")
                .build();
        when(repository.getAllEmployees()).thenReturn(ResponseEntity.ok(resp));

        List<String> out = service.getTopTenSalariedEmployees();
        assertEquals(10, out.size());
        // should be E1..E10 given ascending sort then subList(0,10)
        assertEquals("E1", out.get(0));
        assertEquals("E10", out.get(9));
    }

    @Test
    void deleteEmployee_returnsName_whenDeletionSucceeds() {
        Employee e = emp("DelName", 100);
        when(repository.getEmployeeById("123"))
                .thenReturn(ResponseEntity.ok(ServerResponse.<Employee>builder()
                        .data(e)
                        .status("success")
                        .build()));
        when(repository.deleteEmployee("DelName"))
                .thenReturn(ResponseEntity.ok(ServerResponse.<Boolean>builder()
                        .data(true)
                        .status("success")
                        .build()));

        String result = service.deleteEmployee("123");
        assertEquals("DelName", result);
        verify(repository).deleteEmployee("DelName");
    }

    @Test
    void deleteEmployee_throws_whenGetByIdFails() {
        when(repository.getEmployeeById("404"))
                .thenThrow(new HttpClientErrorException(org.springframework.http.HttpStatusCode.valueOf(404)));
        assertThrows(HttpClientErrorException.class, () -> service.deleteEmployee("404"));
    }
}
