package nc.annuaire.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import nc.annuaire.dto.ProfessionalSummaryDto;
import nc.annuaire.enums.Province;
import nc.annuaire.service.ProfessionalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints des fiches d'annuaire.
 */
@RestController
@RequestMapping("/api/professionals")
@RequiredArgsConstructor
public class ProfessionalController {

    private final ProfessionalService professionalService;

    /**
     * GET /api/professionals?professionId=&cityId=&province= : recherche des fiches actives.
     * Paramètres facultatifs, combinés en ET. province : SUD, NORD ou ILES_LOYAUTE.
     */
    @GetMapping
    public List<ProfessionalSummaryDto> search(
            @RequestParam(required = false) Long professionId,
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Province province) {
        return professionalService.search(professionId, cityId, province);
    }
}
