package com.urmotors.api.location.mapper;

import com.urmotors.api.location.dto.ProvinceRequest;
import com.urmotors.api.location.dto.ProvinceResponse;
import com.urmotors.api.location.entity.Province;
import org.springframework.stereotype.Component;

@Component
public class ProvinceMapper {
    public Province toEntity(ProvinceRequest request) {
        Province province = new Province();
        province.setName(request.name());
        return province;
    }

    public ProvinceResponse toResponse(Province province) {
        return new ProvinceResponse(province.getId(), province.getName());
    }
}
