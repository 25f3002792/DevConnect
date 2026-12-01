package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    // In Memory Storage
    // ConcurrentHashMap - Thread safe hashmap - safe for concurrent requests.
    private final Map<Long, Developer> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);


    @Override
    public List<Project> getAllProjects() {
        return List.of();
    }

    @Override
    public Project getProjectById(Long projectId) {
        return null;
    }

    @Override
    public List<Project> getProjectBySkill(String skill) {
        return List.of();
    }

    @Override
    public List<Project> getProjectByDeveloperId(Long developerId) {
        return List.of();
    }

    @Override
    public Project createProject(Project project) {
        return null;
    }

    @Override
    public Project replaceProject(Long projectId, Project project) {
        return null;
    }

    @Override
    public Project updateProject(Long projectId, Map<String, Object> updatedValues) {
        return null;
    }
}
