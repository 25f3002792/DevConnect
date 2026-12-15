package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Full replacement (PUT) contract for an existing Project.
 * All required fields must be supplied; optional fields omitted or set to {@code null} overwrite existing values.
 * Server-controlled fields ({@code projectId}, {@code projectCreatedAt}) are excluded.
 */
public class ReplaceProjectRequest {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(min = 2, max = 200, message = "Project title must be between 2 and 200 characters")
    private String projectTitle;

    @NotBlank(message = "Project description is required and must not be blank")
    @Size(max = 2000, message = "Project description must not exceed 2000 characters")
    private String projectDescription;

    @NotNull(message = "Owner ID is required")
    @Positive(message = "Owner ID must be a positive number")
    private Long ownerId;

    private List<@NotBlank(message = "Skill name must not be blank") String> skills;

    private List<@NotBlank(message = "Tech stack skill name must not be blank") String> techStack;

    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    private String gitHubUrl;

    private List<@Positive(message = "Member ID must be a positive number") Long> memberIds;

    public ReplaceProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }
}


