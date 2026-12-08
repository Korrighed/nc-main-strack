package nc.annuaire.mapper;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import nc.annuaire.dto.CitySummaryDto;
import nc.annuaire.dto.ProfessionalSummaryDto;
import nc.annuaire.entity.City;
import nc.annuaire.entity.Professional;
import org.springframework.stereotype.Component;

/**
 * Conversion des fiches en DTO. Écrit à la main, sans MapStruct.
 */
@Component
@RequiredArgsConstructor
public class ProfessionalMapper {

    /** Tri alphabétique français : "Le Mont-Dore" avant "Nouméa", accents ignorés dans l'ordre. */
    private static final Comparator<City> BY_FRENCH_NAME =
            Comparator.comparing(City::getName, Collator.getInstance(Locale.FRENCH));

    private final ReferenceMapper referenceMapper;

    /** Fiche → ligne de résultat de recherche. */
    public ProfessionalSummaryDto toSummaryDto(Professional professional) {
        List<CitySummaryDto> cities = professional.getCities().stream()
                .sorted(BY_FRENCH_NAME)
                .map(referenceMapper::toSummaryDto)
                .toList();

        return new ProfessionalSummaryDto(
                professional.getId(),
                professional.getLastName(),
                professional.getFirstName(),
                professional.getPhone(),
                professional.getEmail(),
                referenceMapper.toDto(professional.getProfession()),
                cities);
    }
}
