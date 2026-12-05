package com.urmotors.api.staff.repository;

import com.urmotors.api.staff.entity.JobPosition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobPositionRepository extends JpaRepository<JobPosition, Long> {
    boolean existsByNameIgnoreCase(String name);
}
