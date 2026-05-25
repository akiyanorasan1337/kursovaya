package com.example.maintenance.converter;

import com.example.maintenance.dto.SparePartDTO;
import com.example.maintenance.entity.SparePart;
import org.springframework.stereotype.Component;

@Component
public class SparePartConverter {

    public SparePartDTO toDto(SparePart part) {
        if (part == null) return null;
        return SparePartDTO.builder()
                .id(part.getId())
                .name(part.getName())
                .description(part.getDescription())
                .price(part.getPrice())
                .build();
    }

    public SparePart toEntity(SparePartDTO dto) {
        if (dto == null) return null;
        return SparePart.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .build();
    }

    public void updateEntity(SparePart target, SparePartDTO dto) {
        if (dto.getName() != null) target.setName(dto.getName());
        if (dto.getDescription() != null) target.setDescription(dto.getDescription());
        if (dto.getPrice() != null) target.setPrice(dto.getPrice());
    }
}
