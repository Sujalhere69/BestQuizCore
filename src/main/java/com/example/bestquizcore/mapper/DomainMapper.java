package com.example.bestquizcore.mapper;

import com.example.bestquizcore.dto.DomainDTO;
import com.example.bestquizcore.entity.Domain;
import org.springframework.stereotype.Component;

@Component
public class DomainMapper {
    public DomainDTO toDomainDTO(Domain domain) {
        if (domain == null) return null;
        DomainDTO dto = new DomainDTO();
        dto.setDomainId(domain.getDomainId());
        dto.setName(domain.getName());
        return dto;
    }

    public Domain toDomainEntity(DomainDTO dto) {
        if (dto == null) return null;
        Domain domain = new Domain();
        domain.setDomainId(dto.getDomainId());
        domain.setName(dto.getName());
        return domain;
    }
}
