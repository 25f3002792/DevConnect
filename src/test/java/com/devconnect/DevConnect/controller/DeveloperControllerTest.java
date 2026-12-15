package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperListResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.GlobalExceptionHandler;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.service.DeveloperService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeveloperController.class)
@Import(GlobalExceptionHandler.class)
class DeveloperControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeveloperService developerService;

    private DeveloperResponse sampleDeveloper() {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(1L);
        response.setName("Alice");
        response.setEmail("alice@example.com");
        response.setPhoneNumber("9999999999");
        response.setBio("Backend engineer");
        response.setCity("Bengaluru");
        response.setYearsOfExperience(4.0);
        response.setSkills(List.of("Java", "Spring Boot"));
        return response;
    }

    @Test
    void getAllDevelopers_returnsOkWithListResponse() throws Exception {
        when(developerService.getAllDevelopers())
                .thenReturn(new DeveloperListResponse(List.of(sampleDeveloper())));

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.developers[0].name").value("Alice"));
    }

    @Test
    void getDeveloperById_returnsOkWhenFound() throws Exception {
        when(developerService.getDeveloperById(1L)).thenReturn(sampleDeveloper());

        mockMvc.perform(get("/api/v1/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void getDeveloperById_returnsNotFoundWhenMissing() throws Exception {
        when(developerService.getDeveloperById(99L))
                .thenThrow(new ResourceNotFoundException("Developer not found with id: 99"));

        mockMvc.perform(get("/api/v1/developers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getDevelopersBySkill_returnsOkWithMatchingDevelopers() throws Exception {
        when(developerService.getDevelopersBySkill("Java"))
                .thenReturn(new DeveloperListResponse(List.of(sampleDeveloper())));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.developers[0].skills[0]").value("Java"));
    }

    @Test
    void createDeveloper_returnsCreated() throws Exception {
        when(developerService.createDeveloper(any())).thenReturn(sampleDeveloper());

        String body = """
                {
                  "name": "Alice",
                  "email": "alice@example.com",
                  "phoneNumber": "9999999999",
                  "bio": "Backend engineer",
                  "city": "Bengaluru",
                  "yearsOfExperience": 4.0,
                  "skills": ["Java", "Spring Boot"]
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void createDeveloper_returnsConflictOnDuplicateEmail() throws Exception {
        when(developerService.createDeveloper(any()))
                .thenThrow(new ConflictException("Developer with email already exists"));

        String body = """
                {
                  "name": "Alice",
                  "email": "alice@example.com",
                  "phoneNumber": "9999999999",
                  "bio": "Backend engineer",
                  "yearsOfExperience": 4.0
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void createDeveloper_returnsBadRequestWhenInvalid() throws Exception {
        String body = """
                {
                  "name": "",
                  "email": "not-an-email"
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void replaceDeveloper_returnsOk() throws Exception {
        when(developerService.replaceDeveloper(eq(1L), any())).thenReturn(sampleDeveloper());

        String body = """
                {
                  "name": "Alice",
                  "email": "alice@example.com",
                  "phoneNumber": "9999999999",
                  "bio": "Backend engineer",
                  "yearsOfExperience": 4.0
                }
                """;

        mockMvc.perform(put("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void updateDeveloper_returnsOk() throws Exception {
        when(developerService.updateDeveloper(eq(1L), any())).thenReturn(sampleDeveloper());

        String body = """
                {
                  "city": "Bengaluru"
                }
                """;

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Bengaluru"));
    }
}


