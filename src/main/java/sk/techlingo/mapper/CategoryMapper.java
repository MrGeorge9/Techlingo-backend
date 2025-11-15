package sk.techlingo.mapper;

import org.springframework.stereotype.Component;
import sk.techlingo.dto.CategoryDto;
import sk.techlingo.dto.CategoryTranslationDto;
import sk.techlingo.entity.Category;
import sk.techlingo.entity.CategoryTranslation;

import java.util.HashMap;
import java.util.Map;

@Component
public class CategoryMapper {

    public CategoryDto toDto(Category category) {
        if (category == null) {
            return null;
        }

        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setKey(category.getKey());

        // Map translations
        Map<String, CategoryTranslationDto> translationsMap = new HashMap<>();
        if (category.getTranslations() != null) {
            for (CategoryTranslation translation : category.getTranslations()) {
                CategoryTranslationDto translationDto = new CategoryTranslationDto();
                translationDto.setLanguage(translation.getLanguage());
                translationDto.setName(translation.getName());
                translationsMap.put(translation.getLanguage(), translationDto);
            }
        }
        dto.setTranslations(translationsMap);

        return dto;
    }

    public Category toEntity(CategoryDto dto) {
        if (dto == null) {
            return null;
        }

        Category category = new Category();
        category.setId(dto.getId());
        category.setKey(dto.getKey());

        // Map translations
        if (dto.getTranslations() != null) {
            for (Map.Entry<String, CategoryTranslationDto> entry : dto.getTranslations().entrySet()) {
                CategoryTranslation translation = new CategoryTranslation();
                translation.setLanguage(entry.getValue().getLanguage());
                translation.setName(entry.getValue().getName());
                category.addTranslation(translation);
            }
        }

        return category;
    }

    public void updateEntity(CategoryDto dto, Category category) {
        if (dto == null || category == null) {
            return;
        }

        category.setKey(dto.getKey());

        // Update translations
        category.getTranslations().clear();
        if (dto.getTranslations() != null) {
            for (Map.Entry<String, CategoryTranslationDto> entry : dto.getTranslations().entrySet()) {
                CategoryTranslation translation = new CategoryTranslation();
                translation.setLanguage(entry.getValue().getLanguage());
                translation.setName(entry.getValue().getName());
                category.addTranslation(translation);
            }
        }
    }
}
