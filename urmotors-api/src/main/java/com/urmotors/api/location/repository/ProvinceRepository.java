package com.urmotors.api.location.repository;

import com.urmotors.api.location.entity.Province;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProvinceRepository extends JpaRepository<Province, Long> {
    List<Province> findByDepartmentId(Long departmentId);
}
