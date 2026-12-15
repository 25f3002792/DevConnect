package com.devconnect.DevConnect.dto.developer;

import java.util.List;

public class DeveloperListResponse {

    private List<DeveloperResponse> developers;
    private int count;

    public DeveloperListResponse() {}

    public DeveloperListResponse(List<DeveloperResponse> developers) {
        this.developers = developers;
        this.count = developers != null ? developers.size() : 0;
    }

    public List<DeveloperResponse> getDevelopers() {
        return developers;
    }

    public void setDevelopers(List<DeveloperResponse> developers) {
        this.developers = developers;
        this.count = developers != null ? developers.size() : 0;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
