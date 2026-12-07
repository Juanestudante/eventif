package br.edu.ifce.eventif.repository;

import br.edu.ifce.eventif.model.Atividade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {
}
