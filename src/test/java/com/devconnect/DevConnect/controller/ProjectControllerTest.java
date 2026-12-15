package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.ProjectListResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.GlobalExceptionHandler;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.service.ProjectService;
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

@WebMvcTest(ProjectController.class)
@Import(GlobalExceptionHandler.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    private ProjectResponse sampleProject() {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(10L);
        response.setProjectTitle("DevConnect API");
        response.setProjectDescription("Developer collaboration backend");
        response.setOwnerId(1L);
        response.setOwnerName("Alice");
        response.setSkills(List.of("Java", "PostgreSQL"));
        response.setTechStack(List.of("Spring Boot"));
        return response;
    }

    @Test
    void getAllProjects_returnsOkWithListResponse() throws Exception {
        when(projectService.getAllProjects())
                .thenReturn(new ProjectListResponse(List.of(sampleProject())));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.projects[0].projectTitle").value("DevConnect API"));
    }

    @Test
    void getProjectById_returnsOkWhenFound() throws Exception {
        when(projectService.getProjectById(10L)).thenReturn(sampleProject());

        mockMvc.perform(get("/api/v1/projects/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(10))
                .andExpect(jsonPath("$.ownerId").value(1));
    }

    @Test
    void getProjectById_returnsNotFoundWhenMissing() throws Exception {
        when(projectService.getProjectById(99L))
                .thenThrow(new ResourceNotFoundException("Project not found with id: 99"));

        mockMvc.perform(get("/api/v1/projects/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getProjectsBySkill_returnsOkWithMatchingProjects() throws Exception {
        when(projectService.getProjectsBySkill("Java"))
                .thenReturn(new ProjectListResponse(List.of(sampleProject())));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.projects[0].skills[0]").value("Java"));
    }

    @Test
    void getProjectsByDeveloperId_returnsOkWhenDeveloperExists() throws Exception {
        when(projectService.getProjectsByDeveloperId(1L))
                .thenReturn(new ProjectListResponse(List.of(sampleProject())));

        mockMvc.perform(get("/api/v1/projects/developer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.projects[0].ownerId").value(1));
    }

    @Test
    void getProjectsByDeveloperId_returnsNotFoundWhenDeveloperMissing() throws Exception {
        when(projectService.getProjectsByDeveloperId(99L))
                .thenThrow(new ResourceNotFoundException("Developer not found with id: 99"));

        mockMvc.perform(get("/api/v1/projects/developer/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createProject_returnsCreated() throws Exception {
        when(projectService.createProject(any())).thenReturn(sampleProject());

        String body = """
                {
                  "projectTitle": "DevConnect API",
                  "projectDescription": "Developer collaboration backend",
                  "ownerId": 1,
                  "skills": ["Java", "PostgreSQL"],
                  "techStack": ["Spring Boot"]
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(10));
    }

    @Test
    void createProject_returnsConflictOnDuplicateTitle() throws Exception {
        when(projectService.createProject(any()))
                .thenThrow(new ConflictException("Project with title already exists"));

        String body = """
                {
                  "projectTitle": "DevConnect API",
                  "projectDescription": "Developer collaboration backend",
                  "ownerId": 1
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void replaceProject_returnsOk() throws Exception {
        when(projectService.replaceProject(eq(10L), any())).thenReturn(sampleProject());

        String body = """
                {
                  "projectTitle": "DevConnect API",
                  "projectDescription": "Developer collaboration backend",
                  "ownerId": 1
                }
                """;

        mockMvc.perform(put("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(10));
    }

    @Test
    void updateProject_returnsOk() throws Exception {
        when(projectService.updateProject(eq(10L), any())).thenReturn(sampleProject());

        String body = """
                {
                  "projectDescription": "Updated description"
                }
                """;

        mockMvc.perform(patch("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(10));
    }
}
