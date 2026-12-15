package com.acme.salary.employee;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = {
        "app.seed.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:employee_api;MODE=MySQL"})
@AutoConfigureMockMvc
@Transactional
class EmployeeApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private static String json(String email, String country, String salary) {
        return """
                {"fullName":"Asha Rao","email":"%s","jobTitle":"Software Engineer","department":"Engineering",
                 "country":"%s","salary":%s,"hireDate":"2022-01-15"}
                """.formatted(email, country, salary);
    }

    private void create(String email, String country, String salary) throws Exception {
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(json(email, country, salary)))
                .andExpect(status().isCreated());
    }

    @Test
    void createsEmployeeAndDerivesCurrency() throws Exception {
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(json("asha@acme.com", "IN", "1200000")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.currency").value("INR"))
                .andExpect(jsonPath("$.salaryUsd").value(14400.0));
    }

    @Test
    void rejectsInvalidPayloadWithFieldErrors() throws Exception {
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(json("not-an-email", "IN", "-5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.salary").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void rejectsDuplicateEmailWithConflict() throws Exception {
        create("asha@acme.com", "IN", "1200000");

        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(json("ASHA@acme.com", "US", "100000")))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsUnknownCountry() throws Exception {
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(json("asha@acme.com", "XX", "1000")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void filtersListByCountryAndSearch() throws Exception {
        create("asha@acme.com", "IN", "1200000");
        create("john@acme.com", "US", "100000");

        mvc.perform(get("/api/employees").param("country", "IN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value("asha@acme.com"));

        mvc.perform(get("/api/employees").param("search", "JOHN"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void invalidSortPropertyIsABadRequest() throws Exception {
        mvc.perform(get("/api/employees").param("sort", "doesNotExist,asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForUnknownEmployee() throws Exception {
        mvc.perform(get("/api/employees/999999")).andExpect(status().isNotFound());
    }

    @Test
    void deletesEmployee() throws Exception {
        create("asha@acme.com", "IN", "1200000");
        String id = com.jayway.jsonpath.JsonPath.read(
                mvc.perform(get("/api/employees")).andReturn().getResponse().getContentAsString(),
                "$.content[0].id").toString();

        mvc.perform(delete("/api/employees/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/employees/" + id)).andExpect(status().isNotFound());
    }
}
