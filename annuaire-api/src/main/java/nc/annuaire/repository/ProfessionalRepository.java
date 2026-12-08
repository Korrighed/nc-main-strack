package nc.annuaire.repository;

import java.util.List;
import nc.annuaire.entity.Professional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Accès à la table professional.
 * JpaSpecificationExecutor ajoute findAll(Specification) : requête construite selon les filtres reçus.
 */
public interface ProfessionalRepository extends JpaRepository<Professional, Long>, JpaSpecificationExecutor<Professional> {

    /**
     * Recherche filtrée, triée. Le métier et les communes sont chargés dans la même requête SQL
     * (EntityGraph) : évite une requête supplémentaire par fiche (problème N+1).
     */
    @Override
    @EntityGraph(attributePaths = {"profession", "cities"})
    List<Professional> findAll(Specification<Professional> specification, Sort sort);
}
