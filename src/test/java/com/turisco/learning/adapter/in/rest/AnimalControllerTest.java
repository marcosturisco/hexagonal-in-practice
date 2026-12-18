package com.turisco.learning.adapter.in.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercises the REST adapter end to end: security, validation, error handling and the report.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:${random.uuid};DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class AnimalControllerTest {

    private static final String LION = """
            {"name": "Lion", "species": "Panthera leo", "age": 10}
            """;

    @Autowired
    private MockMvc mvc;

    @Test
    void rejectsAnonymousCalls() throws Exception {
        mvc.perform(get("/zoo/all")).andExpect(status().isUnauthorized());
    }

    @Test
    void onlyAdminsCanRegister() throws Exception {
        mvc.perform(post("/zoo").with(httpBasic("user", "user"))
                        .contentType(MediaType.APPLICATION_JSON).content(LION))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminRegistersAnAnimal() throws Exception {
        mvc.perform(post("/zoo").with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON).content(LION))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Lion"))
                .andExpect(jsonPath("$.status").value("INACTIVE"))
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void returnsBadRequestForANegativeAge() throws Exception {
        mvc.perform(post("/zoo").with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Lion", "species": "Panthera leo", "age": -1}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsBadRequestWhenSpeciesIsMissingAndNotClassified() throws Exception {
        mvc.perform(post("/zoo").with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Lion", "age": 3}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Species is required"));
    }

    @Test
    void classifiesTheSpeciesLocallyWithoutAnApiKey() throws Exception {
        mvc.perform(post("/zoo").with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Tiger", "age": 4, "classifySpecies": true}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.species").value("Panthera tigris"));
    }

    @Test
    void returnsNotFoundForAnUnknownAnimal() throws Exception {
        mvc.perform(get("/zoo/999999").with(httpBasic("user", "user")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Animal not found"));
    }

    @Test
    void returnsNotFoundWhenRemovingAnUnknownAnimal() throws Exception {
        mvc.perform(delete("/zoo/999999").with(httpBasic("admin", "admin")))
                .andExpect(status().isNotFound());
    }

    @Test
    void exportsThePdfReport() throws Exception {
        mvc.perform(get("/zoo/report").param("format", "PDF").with(httpBasic("admin", "admin")))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"));
    }

    @Test
    void healthCheckIsPublic() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }
}
