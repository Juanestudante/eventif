package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.CadastroDto;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Perfil;
import br.edu.ifce.eventif.model.Usuario;
import br.edu.ifce.eventif.repository.PerfilRepository;
import br.edu.ifce.eventif.repository.UsuarioRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PerfilRepository perfilRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** RF01 + RN01: toda conta nova é PARTICIPANTE e o email é único. */
    @Transactional
    public Usuario cadastrar(CadastroDto dto) {
        String email = dto.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new RegraNegocioException("Já existe uma conta cadastrada com este email.");
        }
        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario.getPerfis().add(perfil(Perfil.PARTICIPANTE));
        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAll().stream()
                .sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome()))
                .toList();
    }

    /**
     * RF04: concede ou retira o perfil de organizador.
     * Conforme a matriz de acesso, organizador não se inscreve, então ele troca de PARTICIPANTE para ORGANIZADOR
     * (e volta para PARTICIPANTE quando o perfil é retirado).
     *
     * @return true se virou organizador, false se voltou a ser participante
     */
    @Transactional
    public boolean alternarOrganizador(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
        if (usuario.temPerfil(Perfil.ADMIN)) {
            throw new RegraNegocioException("Não é possível alterar o perfil de um administrador.");
        }
        Perfil participante = perfil(Perfil.PARTICIPANTE);
        Perfil organizador = perfil(Perfil.ORGANIZADOR);
        if (usuario.temPerfil(Perfil.ORGANIZADOR)) {
            usuario.getPerfis().remove(organizador);
            usuario.getPerfis().add(participante);
            return false;
        }
        usuario.getPerfis().remove(participante);
        usuario.getPerfis().add(organizador);
        return true;
    }

    private Perfil perfil(String nome) {
        return perfilRepository.findByNome(nome)
                .orElseThrow(() -> new IllegalStateException("Perfil não cadastrado: " + nome));
    }
}
