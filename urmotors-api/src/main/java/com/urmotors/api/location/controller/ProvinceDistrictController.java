package com.urmotors.api.location.controller;

import com.urmotors.api.location.dto.CreateDistrictRequest;
import com.urmotors.api.location.dto.DistrictResponse;
import com.urmotors.api.location.service.DistrictService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/provinces/{provinceId}/districts")
@RequiredArgsConstructor
public class ProvinceDistrictController {
    private final DistrictService districtService;

    @GetMapping
    public List<DistrictResponse> list(@PathVariable Long provinceId) {
        return districtService.findByProvince(provinceId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DistrictResponse create(@PathVariable Long provinceId,
                                   @Valid @RequestBody CreateDistrictRequest request) {
        return districtService.createForProvince(provinceId, request);
    }
}
