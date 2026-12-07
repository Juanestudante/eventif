package br.edu.ifce.eventif.controller;

import br.edu.ifce.eventif.exception.RegraNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * RI03: quando um service lança RegraNegocioException numa ação (inscrever, cancelar, publicar...),
 * volta pra página de onde a pessoa veio mostrando a mensagem de erro.
 */
@ControllerAdvice
public class RegrasAdvice {

    @ExceptionHandler(RegraNegocioException.class)
    public String tratar(RegraNegocioException ex, HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("erro", ex.getMessage());
        return "redirect:" + destino(request);
    }

    /** Usa só o caminho do Referer (nunca o host), pra não virar redirecionamento aberto. */
    private String destino(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                String path = URI.create(referer).getPath();
                if (path != null && path.startsWith("/")) {
                    return path;
                }
            } catch (IllegalArgumentException ignorado) {
                // Referer inválido: cai na página inicial
            }
        }
        return "/";
    }
}
