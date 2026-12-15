package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null) {
            return new ArrayList<>();
        }
        List<Skill> resolved = new ArrayList<>();
        for (String rawName : skillNames) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }
            String trimmed = rawName.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed)));
            resolved.add(skill);
        }
        return resolved;
    }
}





