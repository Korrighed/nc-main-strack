package nc.annuaire.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import nc.annuaire.dto.ProfessionalSummaryDto;
import nc.annuaire.enums.Province;
import nc.annuaire.mapper.ProfessionalMapper;
import nc.annuaire.repository.ProfessionalRepository;
import nc.annuaire.repository.ProfessionalSpecifications;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logique métier des fiches d'annuaire.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfessionalService {

    /** Ordre des résultats : nom puis prénom. */
    private static final Sort BY_NAME = Sort.by("lastName", "firstName");

    private final ProfessionalRepository professionalRepository;
    private final ProfessionalMapper professionalMapper;

    /**
     * Recherche des fiches actives. Chaque filtre est facultatif (null = ignoré).
     * La conversion en DTO se fait ici, dans la transaction : les relations sont encore accessibles.
     */
    public List<ProfessionalSummaryDto> search(Long professionId, Long cityId, Province province) {
        return professionalRepository
                .findAll(ProfessionalSpecifications.search(professionId, cityId, province), BY_NAME)
                .stream()
                .map(professionalMapper::toSummaryDto)
                .toList();
    }
}
