package oficina.rodalivre.api.exceptions;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
public class ClienteNaoEncontradoException extends ResponseStatusException {
    public ClienteNaoEncontradoException(Long id) { super(HttpStatus.NOT_FOUND, "Cliente não encontrado: " + id); }
}
