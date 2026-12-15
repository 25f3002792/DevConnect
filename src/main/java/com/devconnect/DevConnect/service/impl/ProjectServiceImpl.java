package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectListResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.mapper.ProjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver,
            ProjectMapper projectMapper
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectListResponse getAllProjects() {
        return projectMapper.toListResponse(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectMapper.toResponse(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectListResponse getProjectsBySkill(String skill) {
        return projectMapper.toListResponse(projectRepository.findBySkill(skill));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectListResponse getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        return projectMapper.toListResponse(projectRepository.findByProjectOwnerId(developerId));
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        validateUniqueProjectTitle(request.getProjectTitle(), null);
        Developer owner = findOwnerOrThrow(request.getOwnerId());
        validateMemberIdsExist(request.getMemberIds());
        List<Skill> techStack = skillResolver.resolveSkills(request.getTechStack());

        Project project = projectMapper.toNewEntity(request, owner, techStack);
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        Project existing = findProjectOrThrow(projectId);
        validateUniqueProjectTitle(request.getProjectTitle(), projectId);
        Developer owner = findOwnerOrThrow(request.getOwnerId());
        validateMemberIdsExist(request.getMemberIds());
        List<Skill> techStack = skillResolver.resolveSkills(request.getTechStack());

        projectMapper.applyReplacement(existing, request, owner, techStack);
        return projectMapper.toResponse(projectRepository.save(existing));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, UpdateProjectRequest request) {
        Project existing = findProjectOrThrow(projectId);
        validateUniqueProjectTitle(request.getProjectTitle(), projectId);

        Developer resolvedOwner = request.getOwnerId() != null
                ? findOwnerOrThrow(request.getOwnerId())
                : null;
        validateMemberIdsExist(request.getMemberIds());
        List<Skill> resolvedTechStack = request.getTechStack() != null
                ? skillResolver.resolveSkills(request.getTechStack())
                : null;

        projectMapper.applyPartialUpdate(existing, request, resolvedOwner, resolvedTechStack);
        return projectMapper.toResponse(projectRepository.save(existing));
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }

    private Developer findOwnerOrThrow(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner developer not found with id: " + ownerId));
    }

    private void validateMemberIdsExist(List<Long> memberIds) {
        if (memberIds == null) {
            return;
        }
        for (Long memberId : memberIds) {
            if (memberId == null || !developerRepository.existsById(memberId)) {
                throw new ResourceNotFoundException("Member developer not found with id: " + memberId);
            }
        }
    }

    private void validateUniqueProjectTitle(String projectTitle, Long currentProjectId) {
        if (projectTitle != null) {
            projectRepository.findByProjectTitleIgnoreCase(projectTitle)
                    .filter(found -> !found.getProjectId().equals(currentProjectId))
                    .ifPresent(found -> {
                        throw new ConflictException("Project with title already exists: " + projectTitle);
                    });
        }
    }
}
