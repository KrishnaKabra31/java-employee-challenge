package com.reliaquest.api.model;

import java.io.Serializable;
import java.util.UUID;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class Employee extends EmployeeCreationRequest implements Serializable {
    UUID id;
}
