package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** RF03 (categorias) e RF04 (usuários) numa tela só. Só ROLE_ADMIN. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    public AdminController(CategoriaService categoriaService, UsuarioService usuarioService) {
        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String painel(Model model) {
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("usuarios", usuarioService.listar());
        return "admin/painel";
    }

    @PostMapping("/categorias")
    public String criarCategoria(@RequestParam String nome, RedirectAttributes redirect) {
        categoriaService.criar(nome);
        redirect.addFlashAttribute("sucesso", "Categoria criada.");
        return "redirect:/admin";
    }

    @PostMapping("/categorias/{id}")
    public String renomearCategoria(@PathVariable Long id, @RequestParam String nome, RedirectAttributes redirect) {
        categoriaService.renomear(id, nome);
        redirect.addFlashAttribute("sucesso", "Categoria atualizada.");
        return "redirect:/admin";
    }

    @PostMapping("/categorias/{id}/excluir")
    public String excluirCategoria(@PathVariable Long id, RedirectAttributes redirect) {
        categoriaService.excluir(id);
        redirect.addFlashAttribute("sucesso", "Categoria excluída.");
        return "redirect:/admin";
    }

    @PostMapping("/usuarios/{id}/organizador")
    public String alternarOrganizador(@PathVariable Long id, RedirectAttributes redirect) {
        boolean agoraOrganizador = usuarioService.alternarOrganizador(id);
        redirect.addFlashAttribute("sucesso", agoraOrganizador
                ? "Perfil de organizador concedido."
                : "Perfil de organizador retirado (o usuário voltou a ser participante).");
        return "redirect:/admin";
    }
}
