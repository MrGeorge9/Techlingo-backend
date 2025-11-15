package sk.techlingo.mapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sk.techlingo.dto.TermDto;
import sk.techlingo.dto.TranslationDto;
import sk.techlingo.entity.Term;
import sk.techlingo.entity.TermTranslation;
import sk.techlingo.repository.CategoryRepository;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TermMapper {

    @Autowired
    private CategoryRepository categoryRepository;

    public TermDto toDto(Term term) {
        if (term == null) {
            return null;
        }

        TermDto dto = new TermDto();
        dto.setId(term.getId());
        dto.setSlug(term.getSlug());
        dto.setCategoryKeys(term.getCategoryKeys());
        dto.setCreatedAt(term.getCreatedAt());
        dto.setUpdatedAt(term.getUpdatedAt());

        // Map translations
        Map<String, TranslationDto> translationsMap = new HashMap<>();
        for (TermTranslation translation : term.getTranslations()) {
            TranslationDto translationDto = new TranslationDto();
            translationDto.setTerm(translation.getTermText());
            translationDto.setDefinition(translation.getDefinition());
            translationDto.setExampleUsage(translation.getExampleUsage());
            
            // Get category names for this language - only include if translation exists
            String[] categoryNames = term.getCategoryKeys().stream()
                .map(key -> getCategoryName(key, translation.getLanguage()))
                .filter(name -> name != null) // Only include categories with translation in this language
                .toArray(String[]::new);
            translationDto.setCategories(categoryNames);
            
            translationsMap.put(translation.getLanguage(), translationDto);
        }
        dto.setTranslations(translationsMap);

        return dto;
    }

    public Term toEntity(TermDto dto) {
        if (dto == null) {
            return null;
        }

        Term term = new Term();
        term.setId(dto.getId());
        term.setSlug(dto.getSlug());
        term.setCategoryKeys(dto.getCategoryKeys());

        // Map translations
        if (dto.getTranslations() != null) {
            for (Map.Entry<String, TranslationDto> entry : dto.getTranslations().entrySet()) {
                TermTranslation translation = new TermTranslation();
                translation.setLanguage(entry.getKey());
                translation.setTermText(entry.getValue().getTerm());
                translation.setDefinition(entry.getValue().getDefinition());
                translation.setExampleUsage(entry.getValue().getExampleUsage());
                term.addTranslation(translation);
            }
        }

        return term;
    }

    public void updateEntity(TermDto dto, Term term) {
        if (dto == null || term == null) {
            return;
        }

        term.setSlug(dto.getSlug());
        term.setCategoryKeys(dto.getCategoryKeys());

        // Update translations intelligently
        if (dto.getTranslations() != null) {
            // Create a map of existing translations by language for quick lookup
            Map<String, TermTranslation> existingTranslations = term.getTranslations().stream()
                .collect(Collectors.toMap(TermTranslation::getLanguage, t -> t));

            // Track which languages are in the DTO
            Set<String> dtoLanguages = dto.getTranslations().keySet();

            // Update existing translations or add new ones
            for (Map.Entry<String, TranslationDto> entry : dto.getTranslations().entrySet()) {
                String language = entry.getKey();
                TranslationDto translationDto = entry.getValue();

                TermTranslation translation = existingTranslations.get(language);
                if (translation != null) {
                    // Update existing translation
                    translation.setTermText(translationDto.getTerm());
                    translation.setDefinition(translationDto.getDefinition());
                    translation.setExampleUsage(translationDto.getExampleUsage());
                } else {
                    // Add new translation
                    translation = new TermTranslation();
                    translation.setLanguage(language);
                    translation.setTermText(translationDto.getTerm());
                    translation.setDefinition(translationDto.getDefinition());
                    translation.setExampleUsage(translationDto.getExampleUsage());
                    term.addTranslation(translation);
                }
            }

            // Remove translations that are not in the DTO
            term.getTranslations().removeIf(t -> !dtoLanguages.contains(t.getLanguage()));
        } else {
            // If no translations in DTO, clear all
            term.getTranslations().clear();
        }
    }
    
    private String getCategoryName(String key, String language) {
        return categoryRepository.findByKey(key)
            .flatMap(cat -> cat.getTranslations().stream()
                .filter(trans -> trans.getLanguage().equals(language))
                .findFirst()
                .map(trans -> trans.getName()))
            .orElse(null); // Return null if no translation exists for this language
    }
}
