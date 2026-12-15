package com.devconnect.DevConnect.service.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperListResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DeveloperMapper {

    public Developer toNewEntity(CreateDeveloperRequest request, List<Skill> skills) {
        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setSkills(skills);
        return developer;
    }

    public void applyReplacement(Developer target, ReplaceDeveloperRequest request, List<Skill> skills) {
        target.setName(request.getName());
        target.setEmail(request.getEmail());
        target.setPhoneNumber(request.getPhoneNumber());
        target.setBio(request.getBio());
        target.setCity(request.getCity());
        target.setYearsOfExperience(request.getYearsOfExperience());
        target.setGithubInURL(request.getGithubUrl());
        target.setLinkedInURL(request.getLinkedInUrl());
        target.setSkills(skills);
    }

    public void applyPartialUpdate(Developer target, UpdateDeveloperRequest request, List<Skill> resolvedSkills) {
        if (request.getName() != null) {
            target.setName(request.getName());
        }
        if (request.getEmail() != null) {
            target.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            target.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            target.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            target.setCity(request.getCity());
        }
        if (request.getYearsOfExperience() != null) {
            target.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getGithubUrl() != null) {
            target.setGithubInURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            target.setLinkedInURL(request.getLinkedInUrl());
        }
        if (resolvedSkills != null) {
            target.setSkills(resolvedSkills);
        }
    }

    public DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setSkills(
                developer.getSkills() == null
                        ? Collections.emptyList()
                        : developer.getSkills().stream()
                                .map(Skill::getName)
                                .collect(Collectors.toList())
        );
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public DeveloperListResponse toListResponse(List<Developer> developers) {
        List<DeveloperResponse> items = developers.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return new DeveloperListResponse(items);
    }
}
