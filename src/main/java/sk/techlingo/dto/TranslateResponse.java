package sk.techlingo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TranslateResponse {

    private String translatedText;
    private String sourceLang;
    private String targetLang;
}
