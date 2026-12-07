package br.edu.ifce.eventif.exception;

/** Lançada pelos services quando alguma regra de negócio (RN) é violada. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
