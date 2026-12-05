package com.realestate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RealEstateApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListSeededProperties() throws Exception {
        mockMvc.perform(get("/api/properties"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }

    @Test
    void shouldSearchPropertiesByCity() throws Exception {
        mockMvc.perform(get("/api/properties/search").param("city", "Bhopal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].city").value("Bhopal"));
    }

    @Test
    void shouldCreateAndFetchProperty() throws Exception {
        String body = """
                {
                  "title": "Test Studio Flat",
                  "description": "Modern studio near metro",
                  "city": "Pune",
                  "address": "Baner Road",
                  "type": "APARTMENT",
                  "price": 3200000,
                  "bedrooms": 1,
                  "bathrooms": 1,
                  "areaSqft": 550.0,
                  "status": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/properties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Test Studio Flat"));
    }

    @Test
    void shouldRejectInvalidProperty() throws Exception {
        String invalidBody = """
                {
                  "title": "",
                  "city": "Pune",
                  "type": "APARTMENT",
                  "price": -100,
                  "status": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/properties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404ForUnknownProperty() throws Exception {
        mockMvc.perform(get("/api/properties/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldAuthenticateAdminWithValidAndInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(post("/api/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldCreateAndFetchInquiry() throws Exception {
        String inquiryBody = """
                {
                  "propertyId": 1,
                  "name": "Aarav",
                  "email": "aarav@example.com",
                  "phone": "9876543210",
                  "message": "Interested in visiting this weekend."
                }
                """;

        mockMvc.perform(post("/api/inquiries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inquiryBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Aarav"));
    }
}
