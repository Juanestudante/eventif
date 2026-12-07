package br.edu.ifce.eventif.config;

import br.edu.ifce.eventif.model.*;
import br.edu.ifce.eventif.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Roda quando a aplicação sobe: cria os perfis, o usuário ADMIN (RS07) e os dados de exemplo (RT04).
 * Se o admin já existe (banco já carregado), não faz nada.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;
    private final InscricaoRepository inscricaoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(PerfilRepository perfilRepository, UsuarioRepository usuarioRepository,
                      CategoriaRepository categoriaRepository, EventoRepository eventoRepository,
                      InscricaoRepository inscricaoRepository, PasswordEncoder passwordEncoder) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Perfil participantePerfil = perfil(Perfil.PARTICIPANTE);
        Perfil organizadorPerfil = perfil(Perfil.ORGANIZADOR);
        Perfil adminPerfil = perfil(Perfil.ADMIN);

        if (usuarioRepository.existsByEmail("admin@eventif.com")) {
            return;
        }

        usuario("Administrador", "admin@eventif.com", "admin123", adminPerfil);
        Usuario organizador = usuario("Organizador Demo", "organizador@eventif.com", "organizador123", organizadorPerfil);
        Usuario participante = usuario("Participante Demo", "participante@eventif.com", "participante123", participantePerfil);

        Categoria tecnologia = categoria("Tecnologia");
        Categoria cultura = categoria("Cultura e Extensão");

        LocalDate hoje = LocalDate.now();

        // Evento 1 (Tecnologia)
        LocalDate d1 = hoje.plusDays(14);
        Evento semana = evento("Semana da Computação",
                "Palestras, minicursos e oficinas sobre tecnologia para toda a comunidade do campus.",
                "Auditório Central - IFCE Fortaleza", d1, d1.plusDays(2), tecnologia, organizador);
        atividade(semana, "Inteligência Artificial no mercado de trabalho", TipoAtividade.PALESTRA,
                "Profa. Ana Souza", d1.atTime(19, 0), d1.atTime(21, 0), 2, 40);
        atividade(semana, "Introdução ao Spring Boot", TipoAtividade.MINICURSO,
                "Prof. Carlos Lima", d1.plusDays(1).atTime(14, 0), d1.plusDays(1).atTime(18, 0), 4, 25);
        // só 2 vagas: dá pra testar o erro de vagas esgotadas
        atividade(semana, "Git e GitHub na prática", TipoAtividade.OFICINA,
                "Marcos Silva", d1.plusDays(2).atTime(14, 0), d1.plusDays(2).atTime(17, 0), 3, 2);
        eventoRepository.save(semana);

        // Evento 2 (Cultura e Extensão)
        LocalDate d2 = hoje.plusDays(30);
        Evento jornada = evento("Jornada de Extensão",
                "Apresentação de projetos de extensão e oficinas abertas à comunidade externa.",
                "Bloco de Eventos - IFCE Fortaleza", d2, d2.plusDays(1), cultura, organizador);
        atividade(jornada, "Extensão universitária e comunidade", TipoAtividade.PALESTRA,
                "Profa. Marta Rocha", d2.atTime(9, 0), d2.atTime(11, 0), 2, 50);
        atividade(jornada, "Fotografia com o celular", TipoAtividade.OFICINA,
                "João Pedro Alves", d2.atTime(14, 0), d2.atTime(17, 0), 3, 20);
        eventoRepository.save(jornada);

        // o participante demo já começa inscrito numa atividade da Jornada (serve pra testar presença e certificado)
        Inscricao inscricao = new Inscricao();
        inscricao.setUsuario(participante);
        inscricao.setAtividade(jornada.getAtividades().get(0));
        inscricao.setDataHora(LocalDateTime.now());
        inscricaoRepository.save(inscricao);
    }

    private Perfil perfil(String nome) {
        return perfilRepository.findByNome(nome).orElseGet(() -> perfilRepository.save(new Perfil(nome)));
    }

    private Usuario usuario(String nome, String email, String senha, Perfil perfil) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha(passwordEncoder.encode(senha));
        u.getPerfis().add(perfil);
        return usuarioRepository.save(u);
    }

    private Categoria categoria(String nome) {
        Categoria c = new Categoria();
        c.setNome(nome);
        return categoriaRepository.save(c);
    }

    private Evento evento(String titulo, String descricao, String local, LocalDate inicio, LocalDate fim,
                          Categoria categoria, Usuario organizador) {
        Evento e = new Evento();
        e.setTitulo(titulo);
        e.setDescricao(descricao);
        e.setLocal(local);
        e.setDataInicio(inicio);
        e.setDataFim(fim);
        e.setCategoria(categoria);
        e.setOrganizador(organizador);
        e.setStatus(StatusEvento.PUBLICADO);
        return e;
    }

    private void atividade(Evento evento, String titulo, TipoAtividade tipo, String ministrante,
                           LocalDateTime inicio, LocalDateTime fim, int cargaHoraria, int vagas) {
        Atividade a = new Atividade();
        a.setEvento(evento);
        a.setTitulo(titulo);
        a.setTipo(tipo);
        a.setMinistrante(ministrante);
        a.setInicio(inicio);
        a.setFim(fim);
        a.setCargaHoraria(cargaHoraria);
        a.setVagas(vagas);
        evento.getAtividades().add(a);
    }
}
