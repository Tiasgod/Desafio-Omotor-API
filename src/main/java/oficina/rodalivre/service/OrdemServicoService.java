package oficina.rodalivre.service;
import lombok.RequiredArgsConstructor;
import oficina.rodalivre.api.exceptions.*;
import lombok.extern.slf4j.Slf4j;
import oficina.rodalivre.api.dtos.requests.OrdemServicoRequestDTO;
import oficina.rodalivre.api.dtos.requests.OrdemServicoStatusDTO;
import oficina.rodalivre.api.dtos.responses.OrdemServicoResponseDTO;
import oficina.rodalivre.entity.CatalogoServicoEntity;
import oficina.rodalivre.entity.ClienteServicoEntity;
import oficina.rodalivre.entity.OrdemServicoEntity;
import oficina.rodalivre.entity.enums.StatusOrdem;
import oficina.rodalivre.repository.CatalogoServicoRepository;
import oficina.rodalivre.repository.ClienteServicoRepository;
import oficina.rodalivre.repository.OrdemServicoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import oficina.rodalivre.api.dtos.filters.OrdemServicoFiltroDTO;
import oficina.rodalivre.repository.specifications.OrdemServicoSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrdemServicoService {

    private final OrdemServicoRepository ordemRepository;
    private final ClienteServicoRepository clienteRepository;
    private final CatalogoServicoRepository servicoRepository;

    @Transactional
    public OrdemServicoResponseDTO cadastrar(OrdemServicoRequestDTO request) {

        log.info("Solicitação de nova ordem para clienteId={}, servicoId={}", request.clienteId(), request.servicoId());
        ClienteServicoEntity cliente = clienteRepository
                .buscarPorIdComBloqueio(request.clienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException(request.clienteId()));

        if (!Boolean.TRUE.equals(cliente.getAtivo())) {
            throw new ConflitoNegocioException("Cliente inativo não pode abrir ordens de serviço");
        }

        CatalogoServicoEntity servico = servicoRepository
                .findById(request.servicoId())
                .orElseThrow(() -> new ServicoNaoEncontradoException(request.servicoId()));

        if (!Boolean.TRUE.equals(servico.getAtivo())) {
            throw new ConflitoNegocioException("Serviço inativo não pode ser contratado");
        }

        boolean possuiOrdemAberta =
                ordemRepository.existsByCliente_IdAndStatus(cliente.getId(),StatusOrdem.ABERTA);

        if (possuiOrdemAberta) {
            throw new ConflitoNegocioException("O cliente já possui uma ordem de serviço aberta");
        }

        if (request.valor().signum() <= 0) {
            throw new RegraInvalidaException("O valor da ordem deve ser maior que zero");
        }

        OrdemServicoEntity ordem = OrdemServicoEntity.builder()
                .cliente(cliente)
                .servico(servico)
                .dataEntrada(request.dataEntrada())
                .modeloBicicleta(request.modeloBicicleta())
                .descricao(request.descricao().trim())
                .valor(request.valor())
                .status(StatusOrdem.ABERTA)
                .build();

        return converterParaDTO(ordemRepository.save(ordem));
    }

    @Transactional(readOnly = true)
    public Page<OrdemServicoResponseDTO> listar(StatusOrdem status,Long clienteId,Long servicoId,LocalDateTime dataInicio,LocalDateTime dataFim,Pageable pageable) {

        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new RegraInvalidaException("A data inicial não pode ser posterior à data final");
        }

        var spec = OrdemServicoSpecification.filtrar(new OrdemServicoFiltroDTO(status, clienteId, servicoId, dataInicio, dataFim));

        log.debug("Listando ordens: página={}, tamanho={}", pageable.getPageNumber(), pageable.getPageSize());
        return ordemRepository.findAll(spec, pageable)
                .map(this::converterParaDTO);
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponseDTO buscarPorId(Long id) {

        OrdemServicoEntity ordem = ordemRepository.findById(id)
                .orElseThrow(() -> new OrdemNaoEncontradaException(id));
        return converterParaDTO(ordem);
    }

    @Transactional
    public OrdemServicoResponseDTO atualizarStatus(Long id,OrdemServicoStatusDTO request) {

        OrdemServicoEntity ordem = ordemRepository
                .buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new OrdemNaoEncontradaException(id));
        StatusOrdem statusAtual = ordem.getStatus();
        StatusOrdem novoStatus = request.status();

        if (statusAtual == StatusOrdem.CONCLUIDA || statusAtual == StatusOrdem.CANCELADA) {
            throw new ConflitoNegocioException("Ordens concluídas ou canceladas não podem mudar de status");
        }

        if (novoStatus != StatusOrdem.CONCLUIDA && novoStatus != StatusOrdem.CANCELADA) {
            throw new ConflitoNegocioException("Transição inválida: uma ordem aberta só pode ser concluída ou cancelada");
        }

        log.info("Atualizando status da ordem id={} de {} para {}", id, statusAtual, novoStatus);
        ordem.setStatus(novoStatus);
        return converterParaDTO(ordemRepository.save(ordem));
    }

    private OrdemServicoResponseDTO converterParaDTO(
            OrdemServicoEntity ordem
    ) {

        return new OrdemServicoResponseDTO(ordem.getId(),ordem.getCliente().getId(),ordem.getCliente().getNome(),ordem.getServico().getId(),ordem.getServico().getNome(),ordem.getDataEntrada(),ordem.getModeloBicicleta(),ordem.getDescricao(),ordem.getValor(),ordem.getStatus());
    }
}
