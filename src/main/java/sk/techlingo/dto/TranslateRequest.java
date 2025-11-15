package sk.techlingo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TranslateRequest {

    @NotBlank(message = "Text is required")
    private String text;

    @NotBlank(message = "Source language is required")
    private String from;

    @NotBlank(message = "Target language is required")
    private String to;
}
