package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects() {

    }

    @GetMapping("/{projectId}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long projectId) {

    }

    @GetMapping("/search")
    public ResponseEntity<List<Project>> getProjectBySkill(@RequestParam String skill) {

    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<Project>> getProjectByDeveloperId(@PathVariable Long developerId) {

    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody Project project) {

    }

    @PutMapping("/{projectId}")
    public ResponseEntity<Project> replaceProject(@PathVariable Long projectId,
                                                  @RequestBody Project project) {
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<Project> updateProject(@PathVariable Long projectId,
                                                 @RequestBody Map<String, Object> updatedValues) {

    }



}
