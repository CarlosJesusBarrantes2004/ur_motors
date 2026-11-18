package com.urmotors.api.location.controller;

import com.urmotors.api.location.dto.ProvinceRequest;
import com.urmotors.api.location.dto.ProvinceResponse;
import com.urmotors.api.location.service.ProvinceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments/{departmentId}/provinces")
@RequiredArgsConstructor
public class DepartmentProvinceController {
    private final ProvinceService provinceService;

    @GetMapping
    public List<ProvinceResponse> list(@PathVariable Long departmentId) {
        return provinceService.findByDepartment(departmentId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProvinceResponse create(
            @PathVariable Long departmentId,
            @Valid @RequestBody ProvinceRequest request
    ) {
        return provinceService.createForDepartment(departmentId, request);
    }
}