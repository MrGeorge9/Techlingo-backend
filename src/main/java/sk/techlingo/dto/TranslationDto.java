package sk.techlingo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TranslationDto {

    @NotBlank(message = "Term is required")
    private String term;

    private String definition;

    private String exampleUsage;
    
    private String[] categories;
}
