package sk.techlingo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.techlingo.dto.TermDto;
import sk.techlingo.entity.Term;
import sk.techlingo.exception.ResourceNotFoundException;
import sk.techlingo.mapper.TermMapper;
import sk.techlingo.repository.TermRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TermService {

    private final TermRepository termRepository;
    private final TermMapper termMapper;

    @Transactional(readOnly = true)
    public List<TermDto> getAllTerms() {
        return termRepository.findAll().stream()
                .map(termMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TermDto getTermById(Long id) {
        Term term = termRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Term not found with id: " + id));
        return termMapper.toDto(term);
    }

    @Transactional(readOnly = true)
    public TermDto getTermBySlug(String slug) {
        Term term = termRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Term not found with slug: " + slug));
        return termMapper.toDto(term);
    }

    @Transactional(readOnly = true)
    public List<TermDto> searchTerms(String query, String direction, List<String> categories) {
        List<Term> terms;

        boolean hasQuery = query != null && !query.isBlank();
        boolean hasDirection = direction != null && !direction.isBlank();

        // Parse direction to get source and target languages (e.g., "sk-en" -> source="sk", target="en")
        String sourceLanguage = null;
        String targetLanguage = null;
        if (hasDirection && direction.contains("-")) {
            String[] parts = direction.split("-");
            if (parts.length == 2) {
                sourceLanguage = parts[0];
                targetLanguage = parts[1];
            }
        }

        // Search based on filters - only query and direction (categories ignored)
        if (hasQuery && sourceLanguage != null && targetLanguage != null) {
            // Query + direction (both source and target must exist)
            terms = termRepository.searchByQueryAndDirection(query, sourceLanguage, targetLanguage);
        } else if (sourceLanguage != null && targetLanguage != null) {
            // Only direction (both source and target must exist)
            terms = termRepository.findAllByDirection(sourceLanguage, targetLanguage);
        } else if (hasQuery) {
            // Only query (all languages)
            terms = termRepository.searchByQuery(query);
        } else {
            // No filters - return all
            terms = termRepository.findAllTerms();
        }

        return terms.stream()
                .map(termMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public TermDto createTerm(TermDto termDto) {
        // Check if slug already exists
        if (termRepository.existsBySlug(termDto.getSlug())) {
            throw new IllegalArgumentException("Term with slug '" + termDto.getSlug() + "' already exists");
        }

        Term term = termMapper.toEntity(termDto);
        Term savedTerm = termRepository.save(term);
        return termMapper.toDto(savedTerm);
    }

    @Transactional
    public TermDto updateTerm(Long id, TermDto termDto) {
        Term existingTerm = termRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Term not found with id: " + id));

        // Check if new slug conflicts with another term
        if (!existingTerm.getSlug().equals(termDto.getSlug())
            && termRepository.existsBySlug(termDto.getSlug())) {
            throw new IllegalArgumentException("Term with slug '" + termDto.getSlug() + "' already exists");
        }

        termMapper.updateEntity(termDto, existingTerm);
        Term updatedTerm = termRepository.save(existingTerm);
        return termMapper.toDto(updatedTerm);
    }

    @Transactional
    public void deleteTerm(Long id) {
        if (!termRepository.existsById(id)) {
            throw new ResourceNotFoundException("Term not found with id: " + id);
        }
        termRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Long countTermsCreatedToday() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        return termRepository.countTermsCreatedToday(startOfDay);
    }
}
