package sk.techlingo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {

    private Long id;

    @NotBlank(message = "Category key is required")
    private String key;

    @NotEmpty(message = "At least one translation is required")
    private Map<@NotBlank String, @Valid CategoryTranslationDto> translations;
}
