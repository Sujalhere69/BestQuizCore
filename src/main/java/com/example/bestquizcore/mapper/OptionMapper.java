package com.example.bestquizcore.mapper;

import com.example.bestquizcore.dto.OptionDTO;
import com.example.bestquizcore.entity.Option;
import org.springframework.stereotype.Component;

@Component
public class OptionMapper {
    public OptionDTO toOptionDTO(Option option) {
        if (option == null) return null;
        OptionDTO dto = new OptionDTO();
        dto.setOptionId(option.getOptionId());
        dto.setLabel(option.getLabel());
        dto.setText(option.getText());
        dto.setCorrect(option.isCorrect());
        return dto;
    }

    public Option toOptionEntity(OptionDTO dto) {
        if (dto == null) return null;
        Option option = new Option();
        option.setOptionId(dto.getOptionId());
        option.setLabel(dto.getLabel());
        option.setText(dto.getText());
        option.setCorrect(dto.isCorrect());
        return option;
    }
}
