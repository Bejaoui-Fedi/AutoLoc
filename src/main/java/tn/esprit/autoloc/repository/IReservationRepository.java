package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Reservation;

@Repository
public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    java.util.Optional<Reservation> findFirstByDateDebutAndDateFinOrderByIdReservationDesc(
            java.time.LocalDate dateDebut,
            java.time.LocalDate dateFin
    );

    java.util.List<Reservation> findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long clientId,
            Long vehiculeId,
            java.time.LocalDate dateDebut,
            java.time.LocalDate dateFin
    );

    @EntityGraph(attributePaths = "agence")
    java.util.List<Reservation> findDistinctByAgenceIsNotNullAndContrat_MontantTotalGreaterThan(
            java.math.BigDecimal montantMin
    );
}