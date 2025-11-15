package sk.techlingo.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sk.techlingo.dto.CreateLanguageRequest;
import sk.techlingo.dto.LanguageDto;
import sk.techlingo.dto.UpdateLanguageRequest;
import sk.techlingo.service.LanguageService;

import java.util.List;

/**
 * REST controller for language management.
 */
@RestController
@RequestMapping("/api/languages")
@RequiredArgsConstructor
public class LanguageController {

    private final LanguageService languageService;

    /**
     * Get all languages (public endpoint).
     */
    @GetMapping
    public ResponseEntity<List<LanguageDto>> getAllLanguages(
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        List<LanguageDto> languages = activeOnly
                ? languageService.getActiveLanguages()
                : languageService.getAllLanguages();
        return ResponseEntity.ok(languages);
    }

    /**
     * Get language by ID (public endpoint).
     */
    @GetMapping("/{id}")
    public ResponseEntity<LanguageDto> getLanguageById(@PathVariable Long id) {
        LanguageDto language = languageService.getLanguageById(id);
        return ResponseEntity.ok(language);
    }

    /**
     * Get language by code (public endpoint).
     */
    @GetMapping("/code/{code}")
    public ResponseEntity<LanguageDto> getLanguageByCode(@PathVariable String code) {
        LanguageDto language = languageService.getLanguageByCode(code);
        return ResponseEntity.ok(language);
    }

    /**
     * Create a new language (admin only).
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<LanguageDto> createLanguage(@Valid @RequestBody CreateLanguageRequest request) {
        LanguageDto createdLanguage = languageService.createLanguage(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdLanguage);
    }

    /**
     * Update an existing language (admin only).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<LanguageDto> updateLanguage(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLanguageRequest request) {
        LanguageDto updatedLanguage = languageService.updateLanguage(id, request);
        return ResponseEntity.ok(updatedLanguage);
    }

    /**
     * Toggle language active status (admin only).
     */
    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<LanguageDto> toggleLanguageStatus(@PathVariable Long id) {
        LanguageDto updatedLanguage = languageService.toggleLanguageStatus(id);
        return ResponseEntity.ok(updatedLanguage);
    }

    /**
     * Delete a language (admin only).
     * Will fail if there are term translations using this language.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteLanguage(@PathVariable Long id) {
        languageService.deleteLanguage(id);
        return ResponseEntity.noContent().build();
    }
}
