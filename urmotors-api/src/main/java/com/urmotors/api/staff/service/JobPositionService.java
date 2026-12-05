package com.urmotors.api.staff.service;

import com.urmotors.api.common.exception.ConflictException;
import com.urmotors.api.common.exception.DuplicateResourceException;
import com.urmotors.api.common.exception.ResourceNotFoundException;
import com.urmotors.api.staff.dto.CreateJobPositionRequest;
import com.urmotors.api.staff.dto.JobPositionResponse;
import com.urmotors.api.staff.dto.UpdateJobPositionRequest;
import com.urmotors.api.staff.entity.JobPosition;
import com.urmotors.api.staff.mapper.JobPositionMapper;
import com.urmotors.api.staff.repository.JobPositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobPositionService {
    private final JobPositionRepository jobPositionRepository;
    private final JobPositionMapper jobPositionMapper;

    @PreAuthorize("hasAuthority('staff:read')")
    public List<JobPositionResponse> findAll() {
        return jobPositionRepository.findAll().stream()
                .map(jobPositionMapper::toResponse)
                .toList();
    }

    @PreAuthorize("hasAuthority('staff:create')")
    @Transactional
    public JobPositionResponse save(CreateJobPositionRequest request) {
        if (jobPositionRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Ya existe un cargo con este nombre");
        }

        JobPosition jobPosition = jobPositionMapper.toEntity(request);

        return jobPositionMapper.toResponse(
                jobPositionRepository.save(jobPosition)
        );
    }

    @PreAuthorize("hasAuthority('staff:update')")
    @Transactional
    public JobPositionResponse update(
            Long id,
            UpdateJobPositionRequest request
    ) {
        JobPosition jobPosition = jobPositionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cargo de empleado no encontrado"));

        if (request.name() != null
                && !request.name().equalsIgnoreCase(jobPosition.getName())
                && jobPositionRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Ya existe un cargo de empleado con este nombre");
        }

        jobPositionMapper.applyUpdate(jobPosition, request);

        return jobPositionMapper.toResponse(
                jobPositionRepository.save(jobPosition)
        );
    }

    @PreAuthorize("hasAuthority('staff:change-status')")
    @Transactional
    public void changeStatus(Long id, boolean active) {
        JobPosition jobPosition = jobPositionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cargo de empleado no encontrado"));

        jobPosition.setActive(active);

        jobPositionRepository.save(jobPosition);
    }

    @PreAuthorize("hasAuthority('staff:delete')")
    @Transactional
    public void delete(Long id) {
        JobPosition jobPosition = jobPositionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cargo de empleado no encontrado"));

        if (!jobPosition.getEmployees().isEmpty()) {
            throw new ConflictException("No se puede eliminar un cargo de empleado que está asignado a empleados");
        }

        jobPositionRepository.delete(jobPosition);
    }
}
