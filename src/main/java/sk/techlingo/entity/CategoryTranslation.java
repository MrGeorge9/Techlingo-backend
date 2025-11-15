package sk.techlingo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "category_translations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@IdClass(CategoryTranslationId.class)
public class CategoryTranslation {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Category categoryEntity;

    @Id
    @Column(name = "language", nullable = false, columnDefinition = "VARCHAR(10)")
    private String language;

    @Column(name = "name", nullable = false, columnDefinition = "VARCHAR(200)")
    private String name;
}
