package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.TipoAtividade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public class AtividadeDto {

    private Long id;

    @NotBlank(message = "Informe o título")
    @Size(max = 150, message = "O título pode ter no máximo 150 caracteres")
    private String titulo;

    @NotNull(message = "Escolha o tipo")
    private TipoAtividade tipo;

    @NotBlank(message = "Informe o ministrante")
    private String ministrante;

    @NotNull(message = "Informe o início")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime inicio;

    @NotNull(message = "Informe o fim")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fim;

    @NotNull(message = "Informe a carga horária")
    @Positive(message = "A carga horária deve ser maior que zero")
    private Integer cargaHoraria;

    @NotNull(message = "Informe o número de vagas")
    @Positive(message = "O número de vagas deve ser maior que zero")
    private Integer vagas;

    public static AtividadeDto from(Atividade a) {
        AtividadeDto dto = new AtividadeDto();
        dto.setId(a.getId());
        dto.setTitulo(a.getTitulo());
        dto.setTipo(a.getTipo());
        dto.setMinistrante(a.getMinistrante());
        dto.setInicio(a.getInicio());
        dto.setFim(a.getFim());
        dto.setCargaHoraria(a.getCargaHoraria());
        dto.setVagas(a.getVagas());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public TipoAtividade getTipo() { return tipo; }
    public void setTipo(TipoAtividade tipo) { this.tipo = tipo; }
    public String getMinistrante() { return ministrante; }
    public void setMinistrante(String ministrante) { this.ministrante = ministrante; }
    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }
    public LocalDateTime getFim() { return fim; }
    public void setFim(LocalDateTime fim) { this.fim = fim; }
    public Integer getCargaHoraria() { return cargaHoraria; }
    public void setCargaHoraria(Integer cargaHoraria) { this.cargaHoraria = cargaHoraria; }
    public Integer getVagas() { return vagas; }
    public void setVagas(Integer vagas) { this.vagas = vagas; }
}
