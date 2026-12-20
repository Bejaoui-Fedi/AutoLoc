package tn.esprit.autoloc.dto;

public record ClientReservationCountDTO(
        Long clientId,
        String nom,
        String prenom,
        Long nombreReservations
) {
}
