package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.AtividadeDto;
import br.edu.ifce.eventif.dto.EventoDto;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import br.edu.ifce.eventif.model.TipoAtividade;
import br.edu.ifce.eventif.service.CategoriaService;
import br.edu.ifce.eventif.service.EventoService;
import br.edu.ifce.eventif.service.InscricaoService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** RF05 a RF08. Acesso liberado só pra ROLE_ORGANIZADOR (SecurityConfig) e cada ação confere o dono no service. */
@Controller
@RequestMapping("/organizador")
public class OrganizadorController {

    private final EventoService eventoService;
    private final InscricaoService inscricaoService;
    private final CategoriaService categoriaService;

    public OrganizadorController(EventoService eventoService, InscricaoService inscricaoService,
                                 CategoriaService categoriaService) {
        this.eventoService = eventoService;
        this.inscricaoService = inscricaoService;
        this.categoriaService = categoriaService;
    }

    // ---------------- eventos ----------------

    @GetMapping("/eventos")
    public String meusEventos(Principal principal, Model model) {
        model.addAttribute("eventos", eventoService.listarDoOrganizador(principal.getName()));
        return "organizador/eventos";
    }

    @GetMapping("/eventos/novo")
    public String novoEvento(Model model) {
        model.addAttribute("eventoForm", new EventoDto());
        model.addAttribute("categorias", categoriaService.listar());
        return "organizador/evento-form";
    }

    @PostMapping("/eventos")
    public String criarEvento(@Valid @ModelAttribute("eventoForm") EventoDto form, BindingResult result,
                              Principal principal, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                eventoService.criar(form, principal.getName());
                redirect.addFlashAttribute("sucesso", "Evento criado como rascunho. Adicione as atividades e publique.");
                return "redirect:/organizador/eventos";
            } catch (RegraNegocioException e) {
                result.reject("regra", e.getMessage());
            }
        }
        model.addAttribute("categorias", categoriaService.listar());
        return "organizador/evento-form";
    }

    @GetMapping("/eventos/{id}/editar")
    public String editarEvento(@PathVariable Long id, Principal principal, Model model) {
        Evento evento = eventoService.buscarDoOrganizador(id, principal.getName());
        model.addAttribute("eventoForm", EventoDto.from(evento));
        model.addAttribute("categorias", categoriaService.listar());
        return "organizador/evento-form";
    }

    @PostMapping("/eventos/{id}")
    public String atualizarEvento(@PathVariable Long id, @Valid @ModelAttribute("eventoForm") EventoDto form,
                                  BindingResult result, Principal principal, Model model,
                                  RedirectAttributes redirect) {
        form.setId(id);
        if (!result.hasErrors()) {
            try {
                eventoService.atualizar(id, form, principal.getName());
                redirect.addFlashAttribute("sucesso", "Evento atualizado.");
                return "redirect:/organizador/eventos";
            } catch (RegraNegocioException e) {
                result.reject("regra", e.getMessage());
            }
        } else {
            // mesmo com erro de validação, a checagem do dono tem que acontecer (RS05)
            eventoService.buscarDoOrganizador(id, principal.getName());
        }
        model.addAttribute("categorias", categoriaService.listar());
        return "organizador/evento-form";
    }

    @PostMapping("/eventos/{id}/excluir")
    public String excluirEvento(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        eventoService.excluir(id, principal.getName());
        redirect.addFlashAttribute("sucesso", "Evento excluído.");
        return "redirect:/organizador/eventos";
    }

    @PostMapping("/eventos/{id}/publicar")
    public String publicar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        eventoService.publicar(id, principal.getName());
        redirect.addFlashAttribute("sucesso", "Evento publicado! Agora ele aparece na página inicial.");
        return "redirect:/organizador/eventos";
    }

    @PostMapping("/eventos/{id}/encerrar")
    public String encerrar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        eventoService.encerrar(id, principal.getName());
        redirect.addFlashAttribute("sucesso", "Evento encerrado. Os certificados já podem ser emitidos.");
        return "redirect:/organizador/eventos";
    }

    // ---------------- atividades ----------------

    @GetMapping("/eventos/{eventoId}/atividades")
    public String atividades(@PathVariable Long eventoId, Principal principal, Model model) {
        model.addAttribute("atividadeForm", new AtividadeDto());
        return telaAtividades(eventoId, principal, model);
    }

    @PostMapping("/eventos/{eventoId}/atividades")
    public String criarAtividade(@PathVariable Long eventoId,
                                 @Valid @ModelAttribute("atividadeForm") AtividadeDto form, BindingResult result,
                                 Principal principal, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                eventoService.criarAtividade(eventoId, form, principal.getName());
                redirect.addFlashAttribute("sucesso", "Atividade adicionada.");
                return "redirect:/organizador/eventos/" + eventoId + "/atividades";
            } catch (RegraNegocioException e) {
                result.reject("regra", e.getMessage());
            }
        }
        return telaAtividades(eventoId, principal, model);
    }

    @GetMapping("/atividades/{id}/editar")
    public String editarAtividade(@PathVariable Long id, Principal principal, Model model) {
        Atividade atividade = eventoService.buscarAtividadeDoOrganizador(id, principal.getName());
        model.addAttribute("atividadeForm", AtividadeDto.from(atividade));
        return telaAtividades(atividade.getEvento().getId(), principal, model);
    }

    @PostMapping("/atividades/{id}")
    public String atualizarAtividade(@PathVariable Long id,
                                     @Valid @ModelAttribute("atividadeForm") AtividadeDto form, BindingResult result,
                                     Principal principal, Model model, RedirectAttributes redirect) {
        Atividade atividade = eventoService.buscarAtividadeDoOrganizador(id, principal.getName());
        Long eventoId = atividade.getEvento().getId();
        form.setId(id);
        if (!result.hasErrors()) {
            try {
                eventoService.atualizarAtividade(id, form, principal.getName());
                redirect.addFlashAttribute("sucesso", "Atividade atualizada.");
                return "redirect:/organizador/eventos/" + eventoId + "/atividades";
            } catch (RegraNegocioException e) {
                result.reject("regra", e.getMessage());
            }
        }
        return telaAtividades(eventoId, principal, model);
    }

    @PostMapping("/atividades/{id}/excluir")
    public String excluirAtividade(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        Long eventoId = eventoService.excluirAtividade(id, principal.getName());
        redirect.addFlashAttribute("sucesso", "Atividade excluída.");
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }

    private String telaAtividades(Long eventoId, Principal principal, Model model) {
        model.addAttribute("evento", eventoService.buscarDoOrganizador(eventoId, principal.getName()));
        model.addAttribute("tipos", TipoAtividade.values());
        return "organizador/atividades";
    }

    // ---------------- inscritos e presença (RF08) ----------------

    @GetMapping("/atividades/{id}/inscritos")
    public String inscritos(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("atividade", eventoService.buscarAtividadeDoOrganizador(id, principal.getName()));
        model.addAttribute("inscricoes", inscricaoService.listarInscritos(id, principal.getName()));
        return "organizador/inscritos";
    }

    @PostMapping("/atividades/{id}/presenca")
    public String registrarPresenca(@PathVariable Long id,
                                    @RequestParam(name = "presentes", required = false) List<Long> presentes,
                                    Principal principal, RedirectAttributes redirect) {
        inscricaoService.registrarPresenca(id, presentes, principal.getName());
        redirect.addFlashAttribute("sucesso", "Presença registrada.");
        return "redirect:/organizador/atividades/" + id + "/inscritos";
    }
}
