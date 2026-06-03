package com.gardencareflow.api.care;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PestIssueRepository extends JpaRepository<PestIssue, UUID> {
    List<PestIssue> findByPlantInstanceIdOrderByOccurredAtDesc(UUID plantInstanceId);
}
