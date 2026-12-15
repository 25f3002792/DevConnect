package com.devconnect.DevConnect.service.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectListResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProjectMapper {

    public Project toNewEntity(CreateProjectRequest request, Developer owner, List<Skill> techStack) {
        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setProjectOwner(owner);
        project.setSkills(request.getSkills() != null ? new ArrayList<>(request.getSkills()) : new ArrayList<>());
        project.setTechStack(techStack);
        project.setGitHubUrl(request.getGitHubUrl());
        project.setMemberIds(request.getMemberIds() != null ? new ArrayList<>(request.getMemberIds()) : new ArrayList<>());
        return project;
    }

    public void applyReplacement(Project target, ReplaceProjectRequest request, Developer owner, List<Skill> techStack) {
        target.setProjectTitle(request.getProjectTitle());
        target.setProjectDescription(request.getProjectDescription());
        target.setProjectOwner(owner);
        target.setSkills(request.getSkills() != null ? new ArrayList<>(request.getSkills()) : new ArrayList<>());
        target.setTechStack(techStack);
        target.setGitHubUrl(request.getGitHubUrl());
        target.setMemberIds(request.getMemberIds() != null ? new ArrayList<>(request.getMemberIds()) : new ArrayList<>());
    }

    public void applyPartialUpdate(
            Project target,
            UpdateProjectRequest request,
            Developer resolvedOwner,
            List<Skill> resolvedTechStack
    ) {
        if (request.getProjectTitle() != null) {
            target.setProjectTitle(request.getProjectTitle());
        }
        if (request.getProjectDescription() != null) {
            target.setProjectDescription(request.getProjectDescription());
        }
        if (resolvedOwner != null) {
            target.setProjectOwner(resolvedOwner);
        }
        if (request.getSkills() != null) {
            target.setSkills(new ArrayList<>(request.getSkills()));
        }
        if (resolvedTechStack != null) {
            target.setTechStack(resolvedTechStack);
        }
        if (request.getGitHubUrl() != null) {
            target.setGitHubUrl(request.getGitHubUrl());
        }
        if (request.getMemberIds() != null) {
            target.setMemberIds(new ArrayList<>(request.getMemberIds()));
        }
    }

    public ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        if (project.getProjectOwner() != null) {
            response.setOwnerId(project.getProjectOwner().getId());
            response.setOwnerName(project.getProjectOwner().getName());
        }
        response.setSkills(
                project.getSkills() == null
                        ? Collections.emptyList()
                        : List.copyOf(project.getSkills())
        );
        response.setTechStack(
                project.getTechStack() == null
                        ? Collections.emptyList()
                        : project.getTechStack().stream()
                                .map(Skill::getName)
                                .collect(Collectors.toList())
        );
        response.setGitHubUrl(project.getGitHubUrl());
        response.setMemberIds(
                project.getMemberIds() == null
                        ? Collections.emptyList()
                        : List.copyOf(project.getMemberIds())
        );
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        return response;
    }

    public ProjectListResponse toListResponse(List<Project> projects) {
        List<ProjectResponse> items = projects.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return new ProjectListResponse(items);
    }
}
