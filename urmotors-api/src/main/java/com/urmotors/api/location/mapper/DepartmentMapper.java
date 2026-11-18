package com.urmotors.api.location.mapper;

import com.urmotors.api.location.dto.DepartmentRequest;
import com.urmotors.api.location.dto.DepartmentResponse;
import com.urmotors.api.location.entity.Department;
import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {
    public Department toEntity(DepartmentRequest request) {
        Department department = new Department();
        department.setName(request.name());
        return department;
    }

    public DepartmentResponse toResponse(Department department) {
        return new DepartmentResponse(
                department.getId(),
                department.getName()
        );
    }
}
