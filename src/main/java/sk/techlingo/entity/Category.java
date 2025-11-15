package sk.techlingo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String key; // material, statics, structure, finishing, energy, hvac, other

    @OneToMany(mappedBy = "categoryEntity", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<CategoryTranslation> translations = new HashSet<>();

    // Helper method to add translation
    public void addTranslation(CategoryTranslation translation) {
        translations.add(translation);
        translation.setCategoryEntity(this);
    }

    // Helper method to remove translation
    public void removeTranslation(CategoryTranslation translation) {
        translations.remove(translation);
        translation.setCategoryEntity(null);
    }
}
