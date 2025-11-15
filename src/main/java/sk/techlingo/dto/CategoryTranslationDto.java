package sk.techlingo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryTranslationDto {

    @NotBlank(message = "Language is required")
    private String language;

    @NotBlank(message = "Category name is required")
    private String name;
}
