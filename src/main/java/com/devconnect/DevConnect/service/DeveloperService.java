package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperListResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;

public interface DeveloperService {

    DeveloperListResponse getAllDevelopers();

    DeveloperResponse getDeveloperById(Long id);

    DeveloperListResponse getDevelopersBySkill(String skill);

    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request);

    DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequest request);
}
