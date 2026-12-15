package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByProjectTitleIgnoreCase(String projectTitle);

    List<Project> findByProjectOwnerId(Long developerId);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.skills s LEFT JOIN p.techStack ts " +
           "WHERE LOWER(s) = LOWER(:skill) OR LOWER(ts.name) = LOWER(:skill)")
    List<Project> findBySkill(@Param("skill") String skill);
}


