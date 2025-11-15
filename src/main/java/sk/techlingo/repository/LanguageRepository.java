package sk.techlingo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sk.techlingo.entity.Language;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Language entity.
 */
@Repository
public interface LanguageRepository extends JpaRepository<Language, Long> {

    /**
     * Find language by code.
     */
    Optional<Language> findByCode(String code);

    /**
     * Check if language exists by code.
     */
    boolean existsByCode(String code);

    /**
     * Find all active languages ordered by display order.
     */
    List<Language> findByIsActiveTrueOrderByDisplayOrderAsc();

    /**
     * Find all languages ordered by display order.
     */
    List<Language> findAllByOrderByDisplayOrderAsc();
}
