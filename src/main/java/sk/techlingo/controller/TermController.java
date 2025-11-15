package sk.techlingo.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sk.techlingo.dto.TermDto;
import sk.techlingo.service.TermService;

import java.util.List;

@RestController
@RequestMapping("/api/terms")
@RequiredArgsConstructor
public class TermController {

    private final TermService termService;

    @GetMapping
    public ResponseEntity<List<TermDto>> getTerms(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String dir,
            @RequestParam(required = false) List<String> cat) {

        List<TermDto> terms = termService.searchTerms(q, dir, cat);
        return ResponseEntity.ok(terms);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TermDto> getTermById(@PathVariable Long id) {
        TermDto term = termService.getTermById(id);
        return ResponseEntity.ok(term);
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<TermDto> getTermBySlug(@PathVariable String slug) {
        TermDto term = termService.getTermBySlug(slug);
        return ResponseEntity.ok(term);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<TermDto> createTerm(@Valid @RequestBody TermDto termDto) {
        TermDto createdTerm = termService.createTerm(termDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTerm);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<TermDto> updateTerm(
            @PathVariable Long id,
            @Valid @RequestBody TermDto termDto) {

        TermDto updatedTerm = termService.updateTerm(id, termDto);
        return ResponseEntity.ok(updatedTerm);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteTerm(@PathVariable Long id) {
        termService.deleteTerm(id);
        return ResponseEntity.noContent().build();
    }
}
