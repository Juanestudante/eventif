package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    // consultas derivadas + paginadas (RT02)
    Page<Evento> findByStatus(StatusEvento status, Pageable pageable);

    Page<Evento> findByStatusAndCategoriaId(StatusEvento status, Long categoriaId, Pageable pageable);

    List<Evento> findByOrganizadorEmailOrderByDataInicioDesc(String email);

    boolean existsByCategoriaId(Long categoriaId);
}
