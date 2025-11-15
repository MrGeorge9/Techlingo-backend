package sk.techlingo.mapper;

import org.springframework.stereotype.Component;
import sk.techlingo.dto.LanguageDto;
import sk.techlingo.entity.Language;

/**
 * Mapper for Language entity to DTO conversions.
 */
@Component
public class LanguageMapper {

    /**
     * Convert Language entity to LanguageDto.
     */
    public LanguageDto toDto(Language language) {
        if (language == null) {
            return null;
        }

        return LanguageDto.builder()
                .id(language.getId())
                .code(language.getCode())
                .name(language.getName())
                .nativeName(language.getNativeName())
                .flag(language.getFlag())
                .isActive(language.getIsActive())
                .displayOrder(language.getDisplayOrder())
                .createdAt(language.getCreatedAt())
                .updatedAt(language.getUpdatedAt())
                .build();
    }
}
