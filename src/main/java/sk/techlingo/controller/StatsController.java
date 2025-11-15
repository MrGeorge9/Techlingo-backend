package sk.techlingo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sk.techlingo.dto.StatsDto;
import sk.techlingo.service.CategoryService;
import sk.techlingo.service.TermService;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final TermService termService;
    private final CategoryService categoryService;

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<StatsDto> getStats() {
        Long totalTerms = (long) termService.getAllTerms().size();
        Long termsAddedToday = termService.countTermsCreatedToday();
        Long totalCategories = (long) categoryService.getAllCategories().size();

        StatsDto stats = new StatsDto(totalTerms, termsAddedToday, totalCategories);
        return ResponseEntity.ok(stats);
    }
}
