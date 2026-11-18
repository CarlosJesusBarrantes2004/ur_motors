package com.urmotors.api.location.service;

import com.urmotors.api.common.exception.ResourceNotFoundException;
import com.urmotors.api.location.dto.ProvinceRequest;
import com.urmotors.api.location.dto.ProvinceResponse;
import com.urmotors.api.location.entity.Department;
import com.urmotors.api.location.entity.Province;
import com.urmotors.api.location.mapper.ProvinceMapper;
import com.urmotors.api.location.repository.DepartmentRepository;
import com.urmotors.api.location.repository.ProvinceRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProvinceService {
    private final ProvinceRepository provinceRepository;
    private final DepartmentRepository departmentRepository;
    private final ProvinceMapper provinceMapper;

    @Transactional
    public ProvinceResponse createForDepartment(Long departmentId, ProvinceRequest request) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Departamento no encontrado"));

        Province province = provinceMapper.toEntity(request);
        province.setDepartment(department);

        Province saved = provinceRepository.save(province);

        return provinceMapper.toResponse(saved);
    }

    public List<ProvinceResponse> findByDepartment(Long departmentId) {
        return provinceRepository.findByDepartmentId(departmentId)
                .stream()
                .map(provinceMapper::toResponse)
                .toList();
    }
}
