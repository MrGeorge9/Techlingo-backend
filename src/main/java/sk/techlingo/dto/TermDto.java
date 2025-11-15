package sk.techlingo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TermDto {

    private Long id;

    @NotBlank(message = "Slug is required")
    private String slug;

    private Set<String> categoryKeys;

    private Map<String, TranslationDto> translations = new HashMap<>();

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
