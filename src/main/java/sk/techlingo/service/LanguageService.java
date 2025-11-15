package sk.techlingo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.techlingo.dto.CreateLanguageRequest;
import sk.techlingo.dto.LanguageDto;
import sk.techlingo.dto.UpdateLanguageRequest;
import sk.techlingo.entity.Language;
import sk.techlingo.exception.ResourceNotFoundException;
import sk.techlingo.mapper.LanguageMapper;
import sk.techlingo.repository.LanguageRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing languages.
 */
@Service
@RequiredArgsConstructor
public class LanguageService {

    private final LanguageRepository languageRepository;
    private final LanguageMapper languageMapper;

    /**
     * Get all languages ordered by display order.
     */
    @Transactional(readOnly = true)
    public List<LanguageDto> getAllLanguages() {
        return languageRepository.findAllByOrderByDisplayOrderAsc()
                .stream()
                .map(languageMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get all active languages ordered by display order.
     */
    @Transactional(readOnly = true)
    public List<LanguageDto> getActiveLanguages() {
        return languageRepository.findByIsActiveTrueOrderByDisplayOrderAsc()
                .stream()
                .map(languageMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get language by ID.
     */
    @Transactional(readOnly = true)
    public LanguageDto getLanguageById(Long id) {
        Language language = languageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Language not found with id: " + id));
        return languageMapper.toDto(language);
    }

    /**
     * Get language by code.
     */
    @Transactional(readOnly = true)
    public LanguageDto getLanguageByCode(String code) {
        Language language = languageRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Language not found with code: " + code));
        return languageMapper.toDto(language);
    }

    /**
     * Create a new language.
     */
    @Transactional
    public LanguageDto createLanguage(CreateLanguageRequest request) {
        // Check if language code already exists
        if (languageRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Language with code '" + request.getCode() + "' already exists");
        }

        Language language = Language.builder()
                .code(request.getCode())
                .name(request.getName())
                .nativeName(request.getNativeName())
                .flag(request.getFlag())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .build();

        Language savedLanguage = languageRepository.save(language);
        return languageMapper.toDto(savedLanguage);
    }

    /**
     * Update an existing language.
     */
    @Transactional
    public LanguageDto updateLanguage(Long id, UpdateLanguageRequest request) {
        Language language = languageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Language not found with id: " + id));

        // Update only provided fields
        if (request.getName() != null) {
            language.setName(request.getName());
        }
        if (request.getNativeName() != null) {
            language.setNativeName(request.getNativeName());
        }
        if (request.getFlag() != null) {
            language.setFlag(request.getFlag());
        }
        if (request.getIsActive() != null) {
            language.setIsActive(request.getIsActive());
        }
        if (request.getDisplayOrder() != null) {
            language.setDisplayOrder(request.getDisplayOrder());
        }

        Language updatedLanguage = languageRepository.save(language);
        return languageMapper.toDto(updatedLanguage);
    }

    /**
     * Delete a language.
     * Note: This will fail if there are term translations using this language.
     */
    @Transactional
    public void deleteLanguage(Long id) {
        Language language = languageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Language not found with id: " + id));

        languageRepository.delete(language);
    }

    /**
     * Toggle language active status.
     */
    @Transactional
    public LanguageDto toggleLanguageStatus(Long id) {
        Language language = languageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Language not found with id: " + id));

        language.setIsActive(!language.getIsActive());
        Language updatedLanguage = languageRepository.save(language);
        return languageMapper.toDto(updatedLanguage);
    }
}
