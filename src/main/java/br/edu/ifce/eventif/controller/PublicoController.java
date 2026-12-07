package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.CadastroDto;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.EventoService;
import br.edu.ifce.eventif.service.InscricaoService;
import br.edu.ifce.eventif.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Telas públicas (qualquer pessoa, sem login): home (RF09), detalhes do evento (RF10),
 * cadastro (RF01) e login (RF02). O POST do login e o logout são feitos pelo Spring Security.
 */
@Controller
public class PublicoController {

    private final EventoService eventoService;
    private final CategoriaService categoriaService;
    private final InscricaoService inscricaoService;
    private final UsuarioService usuarioService;

    public PublicoController(EventoService eventoService, CategoriaService categoriaService,
                             InscricaoService inscricaoService, UsuarioService usuarioService) {
        this.eventoService = eventoService;
        this.categoriaService = categoriaService;
        this.inscricaoService = inscricaoService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) Long categoria,
                        @RequestParam(defaultValue = "0") int pagina, Model model) {
        Page<Evento> eventos = eventoService.listarPublicados(categoria, pagina);
        model.addAttribute("eventos", eventos);
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("categoriaSelecionada", categoria);
        return "index";
    }

    @GetMapping("/eventos/{id}")
    public String detalhes(@PathVariable Long id, Principal principal, Model model) {
        // principal é null quando é visitante (sem login)
        String email = principal != null ? principal.getName() : null;
        model.addAttribute("evento", eventoService.buscarParaExibir(id, email));
        model.addAttribute("inscritas", inscricaoService.idsAtividadesInscritas(email, id));
        return "evento-detalhes";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        model.addAttribute("cadastroForm", new CadastroDto());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid @ModelAttribute("cadastroForm") CadastroDto form, BindingResult result,
                            RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                usuarioService.cadastrar(form);
                redirect.addFlashAttribute("sucesso", "Conta criada! Agora é só entrar.");
                return "redirect:/login";
            } catch (RegraNegocioException e) {
                result.rejectValue("email", "email.duplicado", e.getMessage());
            }
        }
        return "cadastro";
    }
}
