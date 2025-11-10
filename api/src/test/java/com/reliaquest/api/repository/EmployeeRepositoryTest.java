package com.reliaquest.api.repository;

import static org.junit.jupiter.api.Assertions.*;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.ServerResponse;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

class EmployeeRepositoryTest {

    private WireMockServer server;
    private EmployeeRepository repo;

    @BeforeEach
    void setUp() throws Exception {
        server = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        server.start();
        WireMock.configureFor("localhost", server.port());
        repo = new EmployeeRepository();
        // inject mockServerUri value
        Field f = EmployeeRepository.class.getDeclaredField("mockServerUri");
        f.setAccessible(true);
        f.set(repo, "http://localhost:" + server.port());
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    @Test
    void getAllEmployees_returnsList() {
        String body =
                "{\"data\":[{\"employee_name\":\"A\",\"employee_salary\":1,\"employee_age\":20,\"employee_title\":\"T\"}],\"status\":\"success\"}";
        server.stubFor(WireMock.get(WireMock.urlEqualTo("/"))
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));

        ResponseEntity<ServerResponse<List<Employee>>> res = repo.getAllEmployees();
        assertEquals(200, res.getStatusCode().value());
        assertEquals(1, res.getBody().getData().size());
    }

    @Test
    void getEmployeeById_returnsEmployee() {
        String body =
                "{\"data\":{\"employee_name\":\"B\",\"employee_salary\":2,\"employee_age\":25,\"employee_title\":\"T\"},\"status\":\"success\"}";
        server.stubFor(WireMock.get(WireMock.urlEqualTo("/123"))
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));

        ResponseEntity<ServerResponse<Employee>> res = repo.getEmployeeById("123");
        assertEquals(200, res.getStatusCode().value());
        assertEquals("B", res.getBody().getData().getEmployee_name());
    }

    @Test
    void createEmployee_postsBody_andReturnsEmployee() {
        String body =
                "{\"data\":{\"employee_name\":\"C\",\"employee_salary\":3,\"employee_age\":30,\"employee_title\":\"T\"},\"status\":\"success\"}";
        server.stubFor(WireMock.post(WireMock.urlEqualTo("/"))
                .withRequestBody(WireMock.matching(".*name.*"))
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));

        ResponseEntity<ServerResponse<Employee>> res = repo.createEmployee(Map.of("name", "X"));
        assertEquals("C", res.getBody().getData().getEmployee_name());
    }

    @Test
    void deleteEmployee_sendsDelete_withBody() {
        String body = "{\"data\":true,\"status\":\"success\"}";
        server.stubFor(WireMock.delete(WireMock.urlEqualTo("/"))
                .withRequestBody(WireMock.matching(".*\\\"name\\\":\\\"Del\\\".*"))
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(body)));

        ResponseEntity<ServerResponse<Boolean>> res = repo.deleteEmployee("Del");
        assertTrue(res.getBody().getData());
    }
}
