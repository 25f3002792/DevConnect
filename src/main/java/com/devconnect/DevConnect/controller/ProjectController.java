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

        List<Project> projects = projectService.getAllProjects();
        if(projects == null || projects.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(projects);


    }

    @GetMapping("/{projectId}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long projectId) {
        Project project = projectService.getProjectById(projectId);

        if (project == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(project);

    }

    @GetMapping("/search")
    public ResponseEntity<List<Project>> getProjectBySkill(@RequestParam String skill) {
        List<Project> projects = projectService.getProjectBySkill(skill);

        if(projects == null || projects.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(projects);
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<Project>> getProjectByDeveloperId(@PathVariable Long developerId) {
        List<Project> projects = projectService.getProjectByDeveloperId(developerId);

        if(projects == null || projects.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(projects);
    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody Project project) {
        Project newProject = projectService.createProject(project);
        if(newProject == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newProject);

    }

    @PutMapping("/{projectId}")
    public ResponseEntity<Project> replaceProject(@PathVariable Long projectId,
                                                  @RequestBody Project project) {
        Project newProject = projectService.replaceProject(projectId, project);
        if(newProject == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(newProject);
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<Project> updateProject(@PathVariable Long projectId,
                                                 @RequestBody Map<String, Object> updatedValues) {
        Project newProject = projectService.updateProject(projectId, updatedValues);
        if(newProject == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(newProject);

    }



}
