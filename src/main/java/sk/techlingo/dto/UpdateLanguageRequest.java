package sk.techlingo.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating an existing language.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateLanguageRequest {

    @Size(max = 100, message = "Language name must not exceed 100 characters")
    private String name;

    @Size(max = 100, message = "Native name must not exceed 100 characters")
    private String nativeName;

    @Size(max = 10, message = "Flag must not exceed 10 characters")
    private String flag;

    private Boolean isActive;

    private Integer displayOrder;
}
