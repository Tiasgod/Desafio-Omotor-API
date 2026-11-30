package oficina.rodalivre.api.exceptions;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
public class ServicoNaoEncontradoException extends ResponseStatusException {
    public ServicoNaoEncontradoException(Long id) { super(HttpStatus.NOT_FOUND, "Serviço não encontrado: " + id); }
}
