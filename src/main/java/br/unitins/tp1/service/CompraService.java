package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.CompraAdministrativaResponseDTO;
import br.unitins.tp1.dto.CompraResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;

public interface CompraService {
    CompraResponseDTO comprar(CompraDTO dto);

    List<CompraResponseDTO> listarHistorico();
    PaginaResponseDTO<CompraResponseDTO> listarHistoricoPaginado(
            int pagina, int tamanho);

    PaginaResponseDTO<CompraAdministrativaResponseDTO> listarTodasParaAdministradorPaginado(
            int pagina, int tamanho);

    CompraResponseDTO buscarPorId(Long compraId);
}
