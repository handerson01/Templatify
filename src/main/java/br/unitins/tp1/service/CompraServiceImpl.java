package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.CompraAdministrativaResponseDTO;
import br.unitins.tp1.dto.CompraResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.Compra;
import br.unitins.tp1.model.ItemCompra;
import br.unitins.tp1.model.Precificacao;
import br.unitins.tp1.model.StatusCompra;
import br.unitins.tp1.model.Template;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.CompraRepository;
import br.unitins.tp1.repository.TemplateRepository;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ForbiddenException;

@ApplicationScoped
public class CompraServiceImpl implements CompraService {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    @Inject
    CompraRepository compraRepository;

    @Inject
    TemplateRepository templateRepository;

    @Inject
    ClienteAutenticadoService clienteAutenticadoService;

    @Inject
    SecurityIdentity identity;

    @Override
    @Transactional
    public CompraResponseDTO comprar(CompraDTO dto) {
        Usuario cliente = clienteAutenticadoService.obterCliente();
        if (dto == null || dto.idsTemplates() == null || dto.idsTemplates().isEmpty()) {
            throw new BadRequestException("Informe ao menos um template para comprar.");
        }

        Set<Long> idsUnicos = new HashSet<>();
        for (Long templateId : dto.idsTemplates()) {
            if (templateId == null || !idsUnicos.add(templateId)) {
                throw new BadRequestException("Os IDs dos templates devem ser únicos e válidos.");
            }
        }

        Compra compra = new Compra();
        compra.setCliente(cliente);
        compra.setDataCompra(LocalDateTime.now());
        compra.setStatus(StatusCompra.CONFIRMADA);

        BigDecimal total = BigDecimal.ZERO;
        String moedaCompra = null;
        for (Long templateId : dto.idsTemplates()) {
            Template template = templateRepository.findAtivoById(templateId);
            if (template == null) {
                throw new NotFoundException("Template não encontrado.");
            }

            PrecoAtual preco = calcularPrecoAtual(template.getPrecificacao(), compra.getDataCompra());
            if (moedaCompra == null) {
                moedaCompra = preco.moeda();
            } else if (!moedaCompra.equals(preco.moeda())) {
                throw new BadRequestException("Uma compra não pode misturar moedas diferentes.");
            }

            ItemCompra item = new ItemCompra();
            item.setCompra(compra);
            item.setTemplate(template);
            item.setNomeTemplate(template.getNome());
            item.setValorUnitario(preco.valor());
            compra.getItens().add(item);
            total = total.add(preco.valor());
        }

        compra.setMoeda(moedaCompra);
        compra.setValorTotal(total.setScale(2, RoundingMode.HALF_UP));
        compraRepository.persist(compra);
        return CompraResponseDTO.fromEntity(compra);
    }

    @Override
    @Transactional
    public List<CompraResponseDTO> listarHistorico() {
        Usuario cliente = clienteAutenticadoService.obterCliente();
        return compraRepository.findByCliente(cliente.getId()).stream()
                .map(CompraResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public PaginaResponseDTO<CompraResponseDTO> listarHistoricoPaginado(
            int pagina, int tamanho) {
        Usuario cliente = clienteAutenticadoService.obterCliente();
        return compraRepository.findByClientePaginado(cliente.getId(), pagina, tamanho)
                .mapear(CompraResponseDTO::fromEntity);
    }

    @Override
    @Transactional
    public PaginaResponseDTO<CompraAdministrativaResponseDTO> listarTodasParaAdministradorPaginado(
            int pagina, int tamanho) {
        if (!identity.hasRole("ADM")) {
            throw new ForbiddenException("Somente administradores podem consultar todas as compras.");
        }
        return compraRepository.findTodasPaginado(pagina, tamanho)
                .mapear(CompraAdministrativaResponseDTO::fromEntity);
    }

    @Override
    @Transactional
    public CompraResponseDTO buscarPorId(Long compraId) {
        Usuario cliente = clienteAutenticadoService.obterCliente();
        Compra compra = compraRepository.findByIdAndCliente(compraId, cliente.getId());
        if (compra == null) {
            throw new NotFoundException("Compra não encontrada.");
        }
        return CompraResponseDTO.fromEntity(compra);
    }

    private PrecoAtual calcularPrecoAtual(Precificacao precificacao, LocalDateTime instanteCompra) {
        if (precificacao == null || precificacao.getValorBase() == null
                || precificacao.getMoeda() == null || precificacao.getMoeda().isBlank()) {
            throw new IllegalStateException("O template não possui uma precificação válida.");
        }

        BigDecimal valorBase = precificacao.getValorBase();
        BigDecimal percentualDesconto = precificacao.getPercentualDesconto();
        boolean promocaoAtiva = percentualDesconto != null
                && percentualDesconto.signum() > 0
                && precificacao.getInicioPromocao() != null
                && precificacao.getFimPromocao() != null
                && !instanteCompra.isBefore(precificacao.getInicioPromocao())
                && !instanteCompra.isAfter(precificacao.getFimPromocao());

        BigDecimal valor = valorBase;
        if (promocaoAtiva) {
            valor = valorBase.multiply(CEM.subtract(percentualDesconto))
                    .divide(CEM, 2, RoundingMode.HALF_UP);
        } else {
            valor = valor.setScale(2, RoundingMode.HALF_UP);
        }

        return new PrecoAtual(valor, precificacao.getMoeda().toUpperCase(Locale.ROOT));
    }

    private record PrecoAtual(BigDecimal valor, String moeda) {
    }
}
