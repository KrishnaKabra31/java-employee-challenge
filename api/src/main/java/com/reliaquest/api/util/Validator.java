package com.reliaquest.api.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Validator<T> {

    public Map<String, List<String>> validate(Object request, Class<T> classType) {
        ObjectMapper objectMapper = new ObjectMapper();
        T employeeRequest = objectMapper.convertValue(request, classType);
        ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
        jakarta.validation.Validator validator = validatorFactory.getValidator();
        Set<ConstraintViolation<T>> violations = validator.validate(employeeRequest);
        if (!violations.isEmpty()) {
            List<String> violationMessage = violations.stream()
                    .map(violation -> violation.getPropertyPath().toString().replaceFirst("employee_", "") + " "
                            + violation.getMessage())
                    .toList();
            Map<String, List<String>> validationResponse = new HashMap<>();
            validationResponse.put("validation_failures", violationMessage);
            return validationResponse;
        }
        return null;
    }
}
