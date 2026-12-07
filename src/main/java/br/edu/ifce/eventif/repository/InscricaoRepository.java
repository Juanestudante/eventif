package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Inscricao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    boolean existsByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);

    long countByAtividadeId(Long atividadeId);

    long countByAtividadeEventoId(Long eventoId);

    List<Inscricao> findByUsuarioIdOrderByAtividadeInicioAsc(Long usuarioId);

    List<Inscricao> findByAtividadeIdOrderByUsuarioNomeAsc(Long atividadeId);

    List<Inscricao> findByUsuarioIdAndAtividadeEventoId(Long usuarioId, Long eventoId);

    List<Inscricao> findByUsuarioIdAndAtividadeEventoIdAndPresenteTrue(Long usuarioId, Long eventoId);
}
