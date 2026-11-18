package com.urmotors.api.location.mapper;

import com.urmotors.api.location.dto.DistrictRequest;
import com.urmotors.api.location.dto.DistrictResponse;
import com.urmotors.api.location.entity.District;
import org.springframework.stereotype.Component;

@Component
public class DistrictMapper {
    public District toEntity(DistrictRequest request) {
        District district = new District();
        district.setName(request.name());
        return district;
    }

    public DistrictResponse toResponse(District district) {
        return new DistrictResponse(district.getId(), district.getName());
    }
}
