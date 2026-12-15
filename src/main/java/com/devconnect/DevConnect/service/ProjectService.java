package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectListResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;

public interface ProjectService {

    ProjectListResponse getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    ProjectListResponse getProjectsBySkill(String skill);

    ProjectListResponse getProjectsByDeveloperId(Long developerId);

    ProjectResponse createProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request);

    ProjectResponse updateProject(Long projectId, UpdateProjectRequest request);
}