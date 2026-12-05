package com.urmotors.api.location.mapper;

import com.urmotors.api.location.dto.CreateProvinceRequest;
import com.urmotors.api.location.dto.ProvinceResponse;
import com.urmotors.api.location.entity.Province;
import org.springframework.stereotype.Component;

@Component
public class ProvinceMapper {
    public Province toEntity(CreateProvinceRequest request) {
        Province province = new Province();
        province.setName(request.name());
        return province;
    }

    public ProvinceResponse toResponse(Province province) {
        return new ProvinceResponse(province.getId(), province.getName());
    }
}
