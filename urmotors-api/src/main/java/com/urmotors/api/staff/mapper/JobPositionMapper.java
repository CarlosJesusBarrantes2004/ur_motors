package com.urmotors.api.staff.mapper;

import com.urmotors.api.staff.dto.CreateJobPositionRequest;
import com.urmotors.api.staff.dto.JobPositionResponse;
import com.urmotors.api.staff.dto.UpdateJobPositionRequest;
import com.urmotors.api.staff.entity.JobPosition;
import org.springframework.stereotype.Component;

@Component
public class JobPositionMapper {
    public JobPosition toEntity(CreateJobPositionRequest request) {
        JobPosition jobPosition = new JobPosition();

        jobPosition.setName(request.name());
        jobPosition.setDescription(request.description());
        jobPosition.setActive(true);

        return jobPosition;
    }

    public void applyUpdate(
            JobPosition jobPosition,
            UpdateJobPositionRequest request
    ) {
        if (request.name() != null) {
            jobPosition.setName(request.name());
        }

        if (request.description() != null) {
            jobPosition.setDescription(request.description());
        }
    }

    public JobPositionResponse toResponse(JobPosition jobPosition) {
        return new JobPositionResponse(
                jobPosition.getId(),
                jobPosition.getName(),
                jobPosition.getDescription(),
                jobPosition.isActive()
        );
    }
}
