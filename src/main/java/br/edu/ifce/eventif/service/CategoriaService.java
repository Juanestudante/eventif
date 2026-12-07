package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** RF03: CRUD de categorias (só o admin chega aqui). */
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, EventoRepository eventoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar() {
        return categoriaRepository.findAllByOrderByNomeAsc();
    }

    @Transactional
    public void criar(String nome) {
        Categoria categoria = new Categoria();
        categoria.setNome(nomeValido(nome));
        categoriaRepository.save(categoria);
    }

    @Transactional
    public void renomear(Long id, String nome) {
        buscar(id).setNome(nomeValido(nome));
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscar(id);
        if (eventoRepository.existsByCategoriaId(id)) {
            throw new RegraNegocioException("Não dá pra excluir: existem eventos usando esta categoria.");
        }
        categoriaRepository.delete(categoria);
    }

    private Categoria buscar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada"));
    }

    private String nomeValido(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("Informe o nome da categoria.");
        }
        return nome.trim();
    }
}
