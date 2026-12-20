package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientReservationCountDTO;

public interface IClientService {
    Client create(Client client);
    Client findById(Long id);
    List<Client> findAll();
    List<ClientReservationCountDTO> findTopClientsByReservationCount();
    Client update(Long id, Client client);
    void deleteById(Long id);
}