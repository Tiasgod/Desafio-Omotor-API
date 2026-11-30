package oficina.rodalivre.entity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BaseEntityTest {
    @Test
    void devePreencherDatasDeAuditoriaNaCriacao() {
        ClienteServicoEntity cliente = ClienteServicoEntity.builder()
            .nome("Teste").email("teste@example.com").telefone("11999999999")
            .cidade("São Paulo").ativo(true).build();
        cliente.preencherCriacao();
        assertNotNull(cliente.getCreatedAt());
        assertNotNull(cliente.getUpdatedAt());
        assertEquals(cliente.getCreatedAt(), cliente.getUpdatedAt());
    }

    @Test
    void deveAtualizarDataSemModificarCriacao() throws InterruptedException {
        CatalogoServicoEntity servico = CatalogoServicoEntity.builder().build();
        servico.preencherCriacao();
        var criado = servico.getCreatedAt();
        var atualizado = servico.getUpdatedAt();
        servico.preencherAtualizacao();
        assertEquals(criado, servico.getCreatedAt());
        assertFalse(servico.getUpdatedAt().isBefore(atualizado));
    }
}
