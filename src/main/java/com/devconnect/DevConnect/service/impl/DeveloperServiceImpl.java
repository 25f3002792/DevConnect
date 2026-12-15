package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperListResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.mapper.DeveloperMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillResolver skillResolver,
            DeveloperMapper developerMapper
    ) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperListResponse getAllDevelopers() {
        return developerMapper.toListResponse(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        return developerMapper.toResponse(findDeveloperOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperListResponse getDevelopersBySkill(String skill) {
        return developerMapper.toListResponse(developerRepository.getDeveloperBySkill(skill));
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        validateUniqueEmailAndPhone(request.getEmail(), request.getPhoneNumber(), null);
        List<Skill> skills = skillResolver.resolveSkills(request.getSkills());
        Developer developer = developerMapper.toNewEntity(request, skills);
        return developerMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        Developer existing = findDeveloperOrThrow(id);
        validateUniqueEmailAndPhone(request.getEmail(), request.getPhoneNumber(), id);
        List<Skill> skills = skillResolver.resolveSkills(request.getSkills());
        developerMapper.applyReplacement(existing, request, skills);
        return developerMapper.toResponse(developerRepository.save(existing));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer existing = findDeveloperOrThrow(id);
        validateUniqueEmailAndPhone(request.getEmail(), request.getPhoneNumber(), id);
        List<Skill> resolvedSkills = request.getSkills() != null
                ? skillResolver.resolveSkills(request.getSkills())
                : null;
        developerMapper.applyPartialUpdate(existing, request, resolvedSkills);
        return developerMapper.toResponse(developerRepository.save(existing));
    }

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));
    }

    private void validateUniqueEmailAndPhone(String email, String phoneNumber, Long currentId) {
        if (email != null) {
            developerRepository.findByEmail(email)
                    .filter(found -> !found.getId().equals(currentId))
                    .ifPresent(found -> {
                        throw new ConflictException("Developer with email already exists: " + email);
                    });
        }
        if (phoneNumber != null) {
            developerRepository.findByPhoneNumber(phoneNumber)
                    .filter(found -> !found.getId().equals(currentId))
                    .ifPresent(found -> {
                        throw new ConflictException("Developer with phone number already exists: " + phoneNumber);
                    });
        }
    }
}
