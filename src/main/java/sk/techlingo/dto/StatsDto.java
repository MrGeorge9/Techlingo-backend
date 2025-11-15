package sk.techlingo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatsDto {

    private Long totalTerms;
    private Long termsAddedToday;
    private Long totalCategories;
}
