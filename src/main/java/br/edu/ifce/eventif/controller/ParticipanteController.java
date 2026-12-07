package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.dto.Certificado;
import br.edu.ifce.eventif.exception.RegraNegocioException;
import br.edu.ifce.eventif.model.Inscricao;
import br.edu.ifce.eventif.service.InscricaoService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * RF11 a RF14. O usuário sempre vem da sessão (Principal), nunca de um campo do formulário (RS06).
 */
@Controller
public class ParticipanteController {

    private final InscricaoService inscricaoService;

    public ParticipanteController(InscricaoService inscricaoService) {
        this.inscricaoService = inscricaoService;
    }

    @GetMapping("/inscricoes")
    public String minhasInscricoes(Principal principal, Model model) {
        model.addAttribute("inscricoes", inscricaoService.minhasInscricoes(principal.getName()));
        return "minhas-inscricoes";
    }

    @PostMapping("/inscricoes/atividade/{atividadeId}")
    public String inscrever(@PathVariable Long atividadeId, Principal principal, RedirectAttributes redirect) {
        Inscricao inscricao = inscricaoService.inscrever(atividadeId, principal.getName());
        redirect.addFlashAttribute("sucesso", "Inscrição realizada com sucesso!");
        return "redirect:/eventos/" + inscricao.getAtividade().getEvento().getId();
    }

    @PostMapping("/inscricoes/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        inscricaoService.cancelar(id, principal.getName());
        redirect.addFlashAttribute("sucesso", "Inscrição cancelada.");
        return "redirect:/inscricoes";
    }

    @GetMapping("/certificados/{eventoId}")
    public String certificado(@PathVariable Long eventoId, Principal principal, Model model,
                              RedirectAttributes redirect) {
        try {
            Certificado certificado = inscricaoService.gerarCertificado(eventoId, principal.getName());
            model.addAttribute("certificado", certificado);
            return "certificado";
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
            return "redirect:/inscricoes";
        }
    }
}
