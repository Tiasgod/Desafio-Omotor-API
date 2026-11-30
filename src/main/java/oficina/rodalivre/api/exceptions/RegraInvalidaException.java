package oficina.rodalivre.api.exceptions;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
public class RegraInvalidaException extends ResponseStatusException {
    public RegraInvalidaException(String mensagem) { super(HttpStatus.BAD_REQUEST, mensagem); }
}
