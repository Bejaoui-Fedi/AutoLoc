package tn.esprit.autoloc.dto;

import java.math.BigDecimal;

public record AgenceRevenueDTO(Long agenceId, String nomAgence, BigDecimal chiffreAffaires) {
}
