package com.urmotors.api.location.service;

import com.urmotors.api.common.exception.ResourceNotFoundException;
import com.urmotors.api.location.dto.DistrictRequest;
import com.urmotors.api.location.dto.DistrictResponse;
import com.urmotors.api.location.entity.District;
import com.urmotors.api.location.entity.Province;
import com.urmotors.api.location.mapper.DistrictMapper;
import com.urmotors.api.location.repository.DistrictRepository;
import com.urmotors.api.location.repository.ProvinceRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DistrictService {
    private final DistrictRepository districtRepository;
    private final ProvinceRepository provinceRepository;
    private final DistrictMapper districtMapper;

    @Transactional
    public DistrictResponse createForProvince(Long provinceId, DistrictRequest request) {
        Province province = provinceRepository.findById(provinceId)
                .orElseThrow(() -> new ResourceNotFoundException("Provincia no encontrada"));

        District district = districtMapper.toEntity(request);
        district.setProvince(province);

        District saved = districtRepository.save(district);

        return districtMapper.toResponse(saved);
    }

    public List<DistrictResponse> findByProvince(Long provinceId) {
        return districtRepository.findByProvinceId(provinceId)
                .stream()
                .map(districtMapper::toResponse)
                .toList();
    }
}
