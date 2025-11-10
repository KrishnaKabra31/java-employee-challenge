package com.reliaquest.api.util;

import static org.junit.jupiter.api.Assertions.*;

import com.reliaquest.api.model.EmployeeCreationRequest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ValidatorTest {

    @Test
    void validate_returnsNull_forValidRequest() {
        Validator<EmployeeCreationRequest> validator = new Validator<>();
        EmployeeCreationRequest req = new EmployeeCreationRequest();
        req.setEmployee_name("John Doe");
        req.setEmployee_age(30);
        req.setEmployee_salary(50000);
        req.setEmployee_title("Engineer");

        Map<String, List<String>> result = validator.validate(req, EmployeeCreationRequest.class);
        assertNull(result);
    }

    @Test
    void validate_returnsViolations_forInvalidRequest() {
        Validator<EmployeeCreationRequest> validator = new Validator<>();
        // Missing required fields will produce constraint violations
        EmployeeCreationRequest req = new EmployeeCreationRequest();
        // age present but out of range to hit @Min/@Max path
        req.setEmployee_age(10);

        Map<String, List<String>> result = validator.validate(req, EmployeeCreationRequest.class);
        assertNotNull(result);
        assertTrue(result.containsKey("validation_failures"));
        // Ensure property path was trimmed from employee_ prefix
        String combined = String.join(",", result.get("validation_failures"));
        assertFalse(combined.contains("employee_"));
    }
}
