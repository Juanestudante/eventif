package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.Certificado;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InscricaoService {

    private final InscricaoRepository inscricaoRepository;
    private final AtividadeRepository atividadeRepository;
    private final UsuarioRepository usuarioRepository;
    private final EventoRepository eventoRepository;
    private final EventoService eventoService;

    public InscricaoService(InscricaoRepository inscricaoRepository, AtividadeRepository atividadeRepository,
                            UsuarioRepository usuarioRepository, EventoRepository eventoRepository,
                            EventoService eventoService) {
        this.inscricaoRepository = inscricaoRepository;
        this.atividadeRepository = atividadeRepository;
        this.usuarioRepository = usuarioRepository;
        this.eventoRepository = eventoRepository;
        this.eventoService = eventoService;
    }

    /** RF11 com RN03, RN04 e RN05. O usuário vem da sessão (RS06), nunca do formulário. */
    @Transactional
    public Inscricao inscrever(Long atividadeId, String email) {
        Atividade atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada"));
        Usuario usuario = usuario(email);

        if (atividade.getEvento().getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só é possível se inscrever em atividades de eventos publicados.");
        }
        if (inscricaoRepository.existsByUsuarioIdAndAtividadeId(usuario.getId(), atividadeId)) {
            throw new RegraNegocioException("Você já está inscrito nesta atividade.");
        }
        if (inscricaoRepository.countByAtividadeId(atividadeId) >= atividade.getVagas()) {
            throw new RegraNegocioException("As vagas desta atividade já se esgotaram.");
        }

        Inscricao inscricao = new Inscricao();
        inscricao.setUsuario(usuario);
        inscricao.setAtividade(atividade);
        inscricao.setDataHora(LocalDateTime.now());
        return inscricaoRepository.save(inscricao);
    }

    /** RF12 com RN06 e RS06. */
    @Transactional
    public void cancelar(Long inscricaoId, String email) {
        Inscricao inscricao = inscricaoRepository.findById(inscricaoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscrição não encontrada"));
        if (!inscricao.getUsuario().getEmail().equals(email)) {
            throw new AccessDeniedException("Esta inscrição não é sua.");
        }
        if (!LocalDateTime.now().isBefore(inscricao.getAtividade().getInicio())) {
            throw new RegraNegocioException("O cancelamento só é permitido antes do início da atividade.");
        }
        inscricaoRepository.delete(inscricao);
    }

    /** RF13 */
    @Transactional(readOnly = true)
    public List<Inscricao> minhasInscricoes(String email) {
        return inscricaoRepository.findByUsuarioIdOrderByAtividadeInicioAsc(usuario(email).getId());
    }

    /** Ids das atividades de um evento em que o usuário já está inscrito (pra tela de detalhes). */
    @Transactional(readOnly = true)
    public Set<Long> idsAtividadesInscritas(String email, Long eventoId) {
        if (email == null) {
            return Set.of();
        }
        return usuarioRepository.findByEmail(email)
                .map(u -> inscricaoRepository.findByUsuarioIdAndAtividadeEventoId(u.getId(), eventoId).stream()
                        .map(i -> i.getAtividade().getId())
                        .collect(Collectors.toSet()))
                .orElse(Set.of());
    }

    // ---------------- organizador (RF08) ----------------

    @Transactional(readOnly = true)
    public List<Inscricao> listarInscritos(Long atividadeId, String emailOrganizador) {
        eventoService.buscarAtividadeDoOrganizador(atividadeId, emailOrganizador);
        return inscricaoRepository.findByAtividadeIdOrderByUsuarioNomeAsc(atividadeId);
    }

    /** Marca presente quem veio nos checkboxes e ausente todo o resto. */
    @Transactional
    public void registrarPresenca(Long atividadeId, List<Long> idsPresentes, String emailOrganizador) {
        eventoService.buscarAtividadeDoOrganizador(atividadeId, emailOrganizador);
        Set<Long> presentes = idsPresentes == null ? Set.of() : new HashSet<>(idsPresentes);
        for (Inscricao inscricao : inscricaoRepository.findByAtividadeIdOrderByUsuarioNomeAsc(atividadeId)) {
            inscricao.setPresente(presentes.contains(inscricao.getId()));
        }
    }

    // ---------------- certificado (RF14, RN07) ----------------

    @Transactional(readOnly = true)
    public Certificado gerarCertificado(Long eventoId, String email) {
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado"));
        if (evento.getStatus() != StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("O certificado só fica disponível depois que o evento é encerrado.");
        }
        Usuario usuario = usuario(email);
        List<Atividade> atividades = inscricaoRepository
                .findByUsuarioIdAndAtividadeEventoIdAndPresenteTrue(usuario.getId(), eventoId).stream()
                .map(Inscricao::getAtividade)
                .sorted((a, b) -> a.getInicio().compareTo(b.getInicio()))
                .toList();
        if (atividades.isEmpty()) {
            throw new RegraNegocioException("Você não tem presença registrada em nenhuma atividade deste evento.");
        }
        return new Certificado(usuario.getNome(), evento, atividades);
    }

    private Usuario usuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuário não encontrado: " + email));
    }
}
