package com.reliaquest.api.model;

import java.io.Serializable;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ServerResponse<T> implements Serializable {
    T data;
    String status;
}
