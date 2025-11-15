package sk.techlingo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating a new language.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateLanguageRequest {

    @NotBlank(message = "Language code is required")
    @Size(min = 2, max = 10, message = "Language code must be between 2 and 10 characters")
    @Pattern(regexp = "^[a-z]{2,10}$", message = "Language code must be lowercase letters only")
    private String code;

    @NotBlank(message = "Language name is required")
    @Size(max = 100, message = "Language name must not exceed 100 characters")
    private String name;

    @Size(max = 100, message = "Native name must not exceed 100 characters")
    private String nativeName;

    @Size(max = 10, message = "Flag must not exceed 10 characters")
    private String flag;

    private Boolean isActive = true;

    private Integer displayOrder = 0;
}
