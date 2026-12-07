package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.AtividadeDto;
import br.edu.ifce.eventif.dto.EventoDto;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.StatusEvento;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.AtividadeRepository;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.repository.InscricaoRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Eventos e atividades: consultas públicas e área do organizador (RF05 a RF07, RF09, RF10). */
@Service
public class EventoService {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final EventoRepository eventoRepository;
    private final AtividadeRepository atividadeRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final InscricaoRepository inscricaoRepository;
    private final int tamanhoPagina;

    public EventoService(EventoRepository eventoRepository, AtividadeRepository atividadeRepository,
                         CategoriaRepository categoriaRepository, UsuarioRepository usuarioRepository,
                         InscricaoRepository inscricaoRepository,
                         @Value("${app.pagina.tamanho:2}") int tamanhoPagina) {
        this.eventoRepository = eventoRepository;
        this.atividadeRepository = atividadeRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.tamanhoPagina = tamanhoPagina;
    }

    // ================= consultas públicas (RF09, RF10) =================

    @Transactional(readOnly = true)
    public Page<Evento> listarPublicados(Long categoriaId, int pagina) {
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), tamanhoPagina, Sort.by("dataInicio"));
        if (categoriaId == null) {
            return eventoRepository.findByStatus(StatusEvento.PUBLICADO, pageable);
        }
        return eventoRepository.findByStatusAndCategoriaId(StatusEvento.PUBLICADO, categoriaId, pageable);
    }

    /** Rascunho só aparece pro próprio organizador; pra qualquer outro é 404. */
    @Transactional(readOnly = true)
    public Evento buscarParaExibir(Long id, String emailLogado) {
        Evento evento = buscar(id);
        boolean dono = emailLogado != null && evento.getOrganizador().getEmail().equals(emailLogado);
        if (evento.getStatus() == StatusEvento.RASCUNHO && !dono) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado");
        }
        return evento;
    }

    // ================= eventos do organizador =================

    @Transactional(readOnly = true)
    public List<Evento> listarDoOrganizador(String email) {
        return eventoRepository.findByOrganizadorEmailOrderByDataInicioDesc(email);
    }

    /** RS05: se o evento não é do organizador logado, lança AccessDeniedException (vira 403). */
    @Transactional(readOnly = true)
    public Evento buscarDoOrganizador(Long id, String email) {
        Evento evento = buscar(id);
        verificarDono(evento, email);
        return evento;
    }

    public void verificarDono(Evento evento, String email) {
        if (!evento.getOrganizador().getEmail().equals(email)) {
            throw new AccessDeniedException("Você não é o organizador deste evento.");
        }
    }

    @Transactional
    public void criar(EventoDto dto, String emailOrganizador) {
        validarPeriodo(dto.getDataInicio(), dto.getDataFim());
        Usuario organizador = usuarioRepository.findByEmail(emailOrganizador).orElseThrow();
        Evento evento = new Evento();
        evento.setOrganizador(organizador);
        evento.setStatus(StatusEvento.RASCUNHO); // RF05: o evento nasce em RASCUNHO
        copiar(dto, evento);
        eventoRepository.save(evento);
    }

    @Transactional
    public void atualizar(Long id, EventoDto dto, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (evento.getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("Evento encerrado não pode ser editado.");
        }
        validarPeriodo(dto.getDataInicio(), dto.getDataFim());
        // as atividades que já existem precisam continuar dentro do novo período (RN02)
        for (Atividade a : evento.getAtividades()) {
            if (a.getInicio().isBefore(dto.getDataInicio().atStartOfDay())
                    || a.getFim().isAfter(dto.getDataFim().atTime(LocalTime.MAX))) {
                throw new RegraNegocioException("A atividade \"" + a.getTitulo()
                        + "\" ficaria fora do novo período do evento.");
            }
        }
        copiar(dto, evento);
    }

    @Transactional
    public void excluir(Long id, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (inscricaoRepository.countByAtividadeEventoId(id) > 0) {
            throw new RegraNegocioException("Não é possível excluir um evento que já tem inscrições.");
        }
        eventoRepository.delete(evento);
    }

    /** RF06: RASCUNHO -> PUBLICADO */
    @Transactional
    public void publicar(Long id, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (evento.getStatus() != StatusEvento.RASCUNHO) {
            throw new RegraNegocioException("Só dá pra publicar um evento que está em rascunho.");
        }
        evento.setStatus(StatusEvento.PUBLICADO);
    }

    /** RF06: PUBLICADO -> ENCERRADO */
    @Transactional
    public void encerrar(Long id, String email) {
        Evento evento = buscarDoOrganizador(id, email);
        if (evento.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só dá pra encerrar um evento que está publicado.");
        }
        evento.setStatus(StatusEvento.ENCERRADO);
    }

    // ================= atividades (RF07) =================

    @Transactional(readOnly = true)
    public Atividade buscarAtividadeDoOrganizador(Long id, String email) {
        Atividade atividade = atividadeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atividade não encontrada"));
        verificarDono(atividade.getEvento(), email);
        return atividade;
    }

    @Transactional
    public void criarAtividade(Long eventoId, AtividadeDto dto, String email) {
        Evento evento = buscarDoOrganizador(eventoId, email);
        validarAtividade(evento, dto);
        Atividade atividade = new Atividade();
        atividade.setEvento(evento);
        copiar(dto, atividade);
        atividadeRepository.save(atividade);
    }

    @Transactional
    public void atualizarAtividade(Long id, AtividadeDto dto, String email) {
        Atividade atividade = buscarAtividadeDoOrganizador(id, email);
        validarAtividade(atividade.getEvento(), dto);
        long inscritos = inscricaoRepository.countByAtividadeId(id);
        if (dto.getVagas() < inscritos) {
            throw new RegraNegocioException("Já existem " + inscritos
                    + " inscritos, então as vagas não podem ser menos que isso.");
        }
        copiar(dto, atividade);
    }

    /** Devolve o id do evento pra controller saber pra onde voltar. */
    @Transactional
    public Long excluirAtividade(Long id, String email) {
        Atividade atividade = buscarAtividadeDoOrganizador(id, email);
        if (inscricaoRepository.countByAtividadeId(id) > 0) {
            throw new RegraNegocioException("Não é possível excluir uma atividade que já tem inscritos.");
        }
        Long eventoId = atividade.getEvento().getId();
        atividadeRepository.delete(atividade);
        return eventoId;
    }

    // ================= auxiliares =================

    private Evento buscar(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado"));
    }

    /** RN02: dataFim >= dataInicio */
    private void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio)) {
            throw new RegraNegocioException("A data de fim deve ser igual ou posterior à data de início.");
        }
    }

    /** RN02: fim > início e atividade dentro do período do evento. */
    private void validarAtividade(Evento evento, AtividadeDto dto) {
        if (evento.getStatus() == StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("Não dá pra mexer nas atividades de um evento encerrado.");
        }
        if (!dto.getFim().isAfter(dto.getInicio())) {
            throw new RegraNegocioException("O fim da atividade deve ser depois do início.");
        }
        LocalDateTime limiteInicio = evento.getDataInicio().atStartOfDay();
        LocalDateTime limiteFim = evento.getDataFim().atTime(LocalTime.MAX);
        if (dto.getInicio().isBefore(limiteInicio) || dto.getFim().isAfter(limiteFim)) {
            throw new RegraNegocioException("A atividade precisa ficar dentro do período do evento ("
                    + evento.getDataInicio().format(DATA) + " a " + evento.getDataFim().format(DATA) + ").");
        }
    }

    private void copiar(EventoDto dto, Evento evento) {
        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new RegraNegocioException("Categoria inválida."));
        evento.setTitulo(dto.getTitulo().trim());
        evento.setDescricao(dto.getDescricao().trim());
        evento.setLocal(dto.getLocal().trim());
        evento.setDataInicio(dto.getDataInicio());
        evento.setDataFim(dto.getDataFim());
        evento.setCategoria(categoria);
    }

    private void copiar(AtividadeDto dto, Atividade atividade) {
        atividade.setTitulo(dto.getTitulo().trim());
        atividade.setTipo(dto.getTipo());
        atividade.setMinistrante(dto.getMinistrante().trim());
        atividade.setInicio(dto.getInicio());
        atividade.setFim(dto.getFim());
        atividade.setCargaHoraria(dto.getCargaHoraria());
        atividade.setVagas(dto.getVagas());
    }
}
