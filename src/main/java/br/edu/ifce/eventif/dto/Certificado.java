package br.edu.ifce.eventif.dto;

import br.edu.ifce.eventif.model.Atividade;
import br.edu.ifce.eventif.model.Evento;
import java.util.List;

/** O certificado não é entidade: é montado na hora a partir das inscrições com presença. */
public class Certificado {

    private final String participante;
    private final Evento evento;
    private final List<Atividade> atividades;
    private final int totalHoras;

    public Certificado(String participante, Evento evento, List<Atividade> atividades) {
        this.participante = participante;
        this.evento = evento;
        this.atividades = atividades;
        this.totalHoras = atividades.stream().mapToInt(Atividade::getCargaHoraria).sum();
    }

    public String getParticipante() { return participante; }
    public Evento getEvento() { return evento; }
    public List<Atividade> getAtividades() { return atividades; }
    public int getTotalHoras() { return totalHoras; }
}
