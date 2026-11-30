package oficina.rodalivre.api.exceptions;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
public class ConflitoNegocioException extends ResponseStatusException {
    public ConflitoNegocioException(String mensagem) { super(HttpStatus.CONFLICT, mensagem); }
}
