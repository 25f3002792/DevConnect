package com.devconnect.DevConnect.dto.project;

import java.util.List;

public class ProjectListResponse {

    private List<ProjectResponse> projects;
    private int count;

    public ProjectListResponse() {}

    public ProjectListResponse(List<ProjectResponse> projects) {
        this.projects = projects;
        this.count = projects != null ? projects.size() : 0;
    }

    public List<ProjectResponse> getProjects() {
        return projects;
    }

    public void setProjects(List<ProjectResponse> projects) {
        this.projects = projects;
        this.count = projects != null ? projects.size() : 0;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
