package sk.techlingo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sk.techlingo.entity.TermTranslation;

import java.util.List;
import java.util.Optional;

@Repository
public interface TermTranslationRepository extends JpaRepository<TermTranslation, Long> {
    
    List<TermTranslation> findByTermEntityId(Long termId);
    
    Optional<TermTranslation> findByTermEntityIdAndLanguage(Long termId, String language);
    
    List<TermTranslation> findByLanguage(String language);
}
