package com.reliaquest.api.repository;

import com.reliaquest.api.config.RestClientConfig;
import com.reliaquest.api.exceptions.RetryException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.ServerResponse;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
public class EmployeeRepository {

    RestClientConfig restClientConfig;

    @Value("${mockserver.uri}")
    private String mockServerUri;

    public EmployeeRepository() {
        restClientConfig = new RestClientConfig();
    }

    public ResponseEntity<ServerResponse<List<Employee>>> getAllEmployees() throws RetryException {
        return restClientConfig.executeRequest(HttpMethod.GET, mockServerUri, null, new ParameterizedTypeReference<>() {
            @Override
            @NonNull public Type getType() {
                return super.getType();
            }
        });
    }

    public ResponseEntity<ServerResponse<Employee>> getEmployeeById(String id) throws RetryException {
        return restClientConfig.executeRequest(
                HttpMethod.GET, mockServerUri + "/" + id, null, new ParameterizedTypeReference<>() {
                    @Override
                    @NonNull public Type getType() {
                        return super.getType();
                    }
                });
    }

    public ResponseEntity<ServerResponse<Employee>> createEmployee(Object employee) throws RetryException {
        return restClientConfig.executeRequest(
                HttpMethod.POST, mockServerUri, employee, new ParameterizedTypeReference<>() {
                    @Override
                    @NonNull public Type getType() {
                        return super.getType();
                    }
                });
    }

    public ResponseEntity<ServerResponse<Boolean>> deleteEmployee(String name) throws RetryException {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", name);
        return restClientConfig.executeRequest(
                HttpMethod.DELETE,
                mockServerUri,
                requestBody,
                new ParameterizedTypeReference<ServerResponse<Boolean>>() {
                    @Override
                    public Type getType() {
                        return super.getType();
                    }
                });
    }
}
