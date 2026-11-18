package com.urmotors.api.location.service;

import com.urmotors.api.location.dto.DepartmentRequest;
import com.urmotors.api.location.dto.DepartmentResponse;
import com.urmotors.api.location.entity.Department;
import com.urmotors.api.location.mapper.DepartmentMapper;
import com.urmotors.api.location.repository.DepartmentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll()
                .stream()
                .map(departmentMapper::toResponse)
                .toList();
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        Department department = departmentMapper.toEntity(request);
        Department saved = departmentRepository.save(department);
        return departmentMapper.toResponse(saved);
    }
}
