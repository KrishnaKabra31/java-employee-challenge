package com.reliaquest.api.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import lombok.Data;

@Data
public class EmployeeCreationRequest implements Serializable {
    @NotBlank
    @JsonAlias("name")
    private String employee_name;

    @NotNull @Positive @JsonAlias("salary")
    private Integer employee_salary;

    @Min(16)
    @Max(75)
    @NotNull @JsonAlias("age")
    private Integer employee_age;

    @NotBlank
    @JsonAlias("title")
    private String employee_title;
}
