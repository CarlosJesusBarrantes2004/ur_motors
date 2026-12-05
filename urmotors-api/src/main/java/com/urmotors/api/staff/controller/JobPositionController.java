package com.urmotors.api.staff.controller;

import com.urmotors.api.staff.dto.CreateJobPositionRequest;
import com.urmotors.api.staff.dto.JobPositionResponse;
import com.urmotors.api.staff.dto.UpdateJobPositionRequest;
import com.urmotors.api.staff.service.JobPositionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/positions")
@RequiredArgsConstructor
public class JobPositionController {
    private final JobPositionService jobPositionService;

    @GetMapping
    public List<JobPositionResponse> getAllJobPositions() {
        return jobPositionService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobPositionResponse createJobPosition(
            @Valid @RequestBody CreateJobPositionRequest request
    ) {
        return jobPositionService.save(request);
    }

    @PatchMapping("/{id}")
    public JobPositionResponse updateJobPosition(
            @PathVariable Long id,
            @Valid @RequestBody UpdateJobPositionRequest request
    ) {
        return jobPositionService.update(id, request);
    }

    @PatchMapping("/{id}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activateJobPosition(@PathVariable Long id) {
        jobPositionService.changeStatus(id, true);
    }


    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateJobPosition(@PathVariable Long id) {
        jobPositionService.changeStatus(id, false);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteJobPosition(@PathVariable Long id) {
        jobPositionService.delete(id);
    }
}
