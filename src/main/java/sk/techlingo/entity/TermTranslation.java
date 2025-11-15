package sk.techlingo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "term_translations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@IdClass(TermTranslationId.class)
public class TermTranslation {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "term_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Term termEntity;

    @Id
    @Column(name = "language", nullable = false, columnDefinition = "VARCHAR(10)")
    private String language;

    @Column(name = "term", nullable = false, columnDefinition = "VARCHAR(500)")
    private String termText;

    @Column(name = "definition", columnDefinition = "TEXT")
    private String definition;

    @Column(name = "example_usage", columnDefinition = "TEXT")
    private String exampleUsage;
}
