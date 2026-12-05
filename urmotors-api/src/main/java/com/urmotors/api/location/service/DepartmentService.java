package com.urmotors.api.location.service;

import com.urmotors.api.location.dto.CreateDepartmentRequest;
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
    public DepartmentResponse create(CreateDepartmentRequest request) {
        Department department = departmentMapper.toEntity(request);
        return departmentMapper.toResponse(departmentRepository.save(department));
    }
}
