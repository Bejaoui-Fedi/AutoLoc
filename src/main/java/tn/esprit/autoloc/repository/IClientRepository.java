package tn.esprit.autoloc.repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientReservationCountDTO;

@Repository
public interface IClientRepository extends JpaRepository<Client, Long> {
    java.util.Optional<Client> findByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);

    @Query("""
            select new tn.esprit.autoloc.dto.ClientReservationCountDTO(
                c.idClient, c.nom, c.prenom, count(r)
            )
            from Client c
            join c.reservations r
            group by c.idClient, c.nom, c.prenom
            order by count(r) desc, c.nom asc, c.prenom asc
            """)
    List<ClientReservationCountDTO> findClientsByReservationCount(Pageable pageable);
}