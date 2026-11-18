package com.urmotors.api.location.repository;

import com.urmotors.api.location.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
