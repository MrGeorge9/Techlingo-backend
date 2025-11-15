package sk.techlingo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sk.techlingo.entity.Term;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TermRepository extends JpaRepository<Term, Long> {

    Optional<Term> findBySlug(String slug);

    boolean existsBySlug(String slug);

    // Get all terms
    @Query(value = "SELECT DISTINCT t.* FROM terms t", nativeQuery = true)
    List<Term> findAllTerms();

    // Search by query only (all languages)
    @Query(value = "SELECT DISTINCT t.* FROM terms t " +
           "JOIN term_translations tr ON t.id = tr.term_id WHERE " +
           "tr.term ILIKE CONCAT('%', :query, '%') OR " +
           "tr.definition ILIKE CONCAT('%', :query, '%') OR " +
           "tr.example_usage ILIKE CONCAT('%', :query, '%')",
           nativeQuery = true)
    List<Term> searchByQuery(@Param("query") String query);

    // Search by query in specific language (old - searches only in source)
    @Query(value = "SELECT DISTINCT t.* FROM terms t " +
           "JOIN term_translations tr ON t.id = tr.term_id WHERE " +
           "tr.language = :language AND (" +
           "tr.term ILIKE CONCAT('%', :query, '%') OR " +
           "tr.definition ILIKE CONCAT('%', :query, '%') OR " +
           "tr.example_usage ILIKE CONCAT('%', :query, '%'))",
           nativeQuery = true)
    List<Term> searchByQueryAndLanguage(@Param("query") String query, @Param("language") String language);

    // Search by query and direction (source-target) - only terms with both translations
    @Query(value = "SELECT DISTINCT t.* FROM terms t " +
           "JOIN term_translations tr_src ON t.id = tr_src.term_id " +
           "JOIN term_translations tr_tgt ON t.id = tr_tgt.term_id " +
           "WHERE tr_src.language = :sourceLanguage " +
           "AND tr_tgt.language = :targetLanguage " +
           "AND tr_src.term IS NOT NULL AND tr_src.term != '' " +
           "AND tr_tgt.term IS NOT NULL AND tr_tgt.term != '' " +
           "AND (tr_src.term ILIKE CONCAT('%', :query, '%') OR " +
           "tr_src.definition ILIKE CONCAT('%', :query, '%') OR " +
           "tr_src.example_usage ILIKE CONCAT('%', :query, '%'))",
           nativeQuery = true)
    List<Term> searchByQueryAndDirection(@Param("query") String query,
                                         @Param("sourceLanguage") String sourceLanguage,
                                         @Param("targetLanguage") String targetLanguage);

    // Filter by categories only
    @Query(value = "SELECT DISTINCT t.* FROM terms t " +
           "JOIN term_categories c ON t.id = c.term_id WHERE c.category_key IN (:categories)",
           nativeQuery = true)
    List<Term> findByCategories(@Param("categories") List<String> categories);

    // Search by query AND filter by categories (all languages)
    @Query(value = "SELECT DISTINCT t.* FROM terms t " +
           "JOIN term_translations tr ON t.id = tr.term_id " +
           "JOIN term_categories c ON t.id = c.term_id WHERE " +
           "(tr.term ILIKE CONCAT('%', :query, '%') OR " +
           "tr.definition ILIKE CONCAT('%', :query, '%') OR " +
           "tr.example_usage ILIKE CONCAT('%', :query, '%')) AND " +
           "c.category_key IN (:categories)",
           nativeQuery = true)
    List<Term> searchByQueryAndCategories(@Param("query") String query,
                                          @Param("categories") List<String> categories);

    // Search by query in specific language AND filter by categories (old)
    @Query(value = "SELECT DISTINCT t.* FROM terms t " +
           "JOIN term_translations tr ON t.id = tr.term_id " +
           "JOIN term_categories c ON t.id = c.term_id WHERE " +
           "tr.language = :language AND " +
           "(tr.term ILIKE CONCAT('%', :query, '%') OR " +
           "tr.definition ILIKE CONCAT('%', :query, '%') OR " +
           "tr.example_usage ILIKE CONCAT('%', :query, '%')) AND " +
           "c.category_key IN (:categories)",
           nativeQuery = true)
    List<Term> searchByQueryLanguageAndCategories(@Param("query") String query,
                                                   @Param("language") String language,
                                                   @Param("categories") List<String> categories);

    // Search by query, direction and categories - only terms with both translations
    @Query(value = "SELECT DISTINCT t.* FROM terms t " +
           "JOIN term_translations tr_src ON t.id = tr_src.term_id " +
           "JOIN term_translations tr_tgt ON t.id = tr_tgt.term_id " +
           "JOIN term_categories c ON t.id = c.term_id " +
           "WHERE tr_src.language = :sourceLanguage " +
           "AND tr_tgt.language = :targetLanguage " +
           "AND tr_src.term IS NOT NULL AND tr_src.term != '' " +
           "AND tr_tgt.term IS NOT NULL AND tr_tgt.term != '' " +
           "AND (tr_src.term ILIKE CONCAT('%', :query, '%') OR " +
           "tr_src.definition ILIKE CONCAT('%', :query, '%') OR " +
           "tr_src.example_usage ILIKE CONCAT('%', :query, '%')) " +
           "AND c.category_key IN (:categories)",
           nativeQuery = true)
    List<Term> searchByQueryDirectionAndCategories(@Param("query") String query,
                                                    @Param("sourceLanguage") String sourceLanguage,
                                                    @Param("targetLanguage") String targetLanguage,
                                                    @Param("categories") List<String> categories);

    // Get all terms with specific direction (both translations must exist)
    @Query(value = "SELECT DISTINCT t.* FROM terms t " +
           "JOIN term_translations tr_src ON t.id = tr_src.term_id " +
           "JOIN term_translations tr_tgt ON t.id = tr_tgt.term_id " +
           "WHERE tr_src.language = :sourceLanguage " +
           "AND tr_tgt.language = :targetLanguage " +
           "AND tr_src.term IS NOT NULL AND tr_src.term != '' " +
           "AND tr_tgt.term IS NOT NULL AND tr_tgt.term != ''",
           nativeQuery = true)
    List<Term> findAllByDirection(@Param("sourceLanguage") String sourceLanguage,
                                   @Param("targetLanguage") String targetLanguage);

    // Get terms by direction and categories
    @Query(value = "SELECT DISTINCT t.* FROM terms t " +
           "JOIN term_translations tr_src ON t.id = tr_src.term_id " +
           "JOIN term_translations tr_tgt ON t.id = tr_tgt.term_id " +
           "JOIN term_categories c ON t.id = c.term_id " +
           "WHERE tr_src.language = :sourceLanguage " +
           "AND tr_tgt.language = :targetLanguage " +
           "AND tr_src.term IS NOT NULL AND tr_src.term != '' " +
           "AND tr_tgt.term IS NOT NULL AND tr_tgt.term != '' " +
           "AND c.category_key IN (:categories)",
           nativeQuery = true)
    List<Term> findByDirectionAndCategories(@Param("sourceLanguage") String sourceLanguage,
                                            @Param("targetLanguage") String targetLanguage,
                                            @Param("categories") List<String> categories);

    // Find terms created today
    @Query("SELECT COUNT(t) FROM Term t WHERE t.createdAt >= :startOfDay")
    Long countTermsCreatedToday(@Param("startOfDay") LocalDateTime startOfDay);
}
