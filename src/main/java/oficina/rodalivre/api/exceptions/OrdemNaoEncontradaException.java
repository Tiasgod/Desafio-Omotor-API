package oficina.rodalivre.api.exceptions;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
public class OrdemNaoEncontradaException extends ResponseStatusException {
    public OrdemNaoEncontradaException(Long id) { super(HttpStatus.NOT_FOUND, "Ordem de serviço não encontrada: " + id); }
}
