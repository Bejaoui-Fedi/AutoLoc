package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.AgenceRevenueDTO;

@Repository
public interface IContratRepository extends JpaRepository<Contrat, Long> {
    @Query("""
            select new tn.esprit.autoloc.dto.AgenceRevenueDTO(
                r.agence.idAgence, r.agence.nom, sum(c.montantTotal)
            )
            from Contrat c
            join c.reservation r
            where r.agence is not null
            group by r.agence.idAgence, r.agence.nom
            order by r.agence.nom
            """)
    List<AgenceRevenueDTO> calculateRevenueByAgency();

    @Query("select c from Contrat c where c.dateFin between :firstDate and :lastDate")
    List<Contrat> findEndingBetween(
            @Param("firstDate") LocalDate firstDate,
            @Param("lastDate") LocalDate lastDate
    );
}