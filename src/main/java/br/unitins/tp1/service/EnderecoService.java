package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.dto.PaginaResponseDTO;

public interface EnderecoService {
    List<EnderecoResponseDTO> listarAcessiveis();
    PaginaResponseDTO<EnderecoResponseDTO> listarAcessiveisPaginado(
            int pagina, int tamanho);

    EnderecoResponseDTO buscarAcessivel(Long enderecoId);

    List<EnderecoResponseDTO> listarDoClienteParaAdm(Long clienteId);
    PaginaResponseDTO<EnderecoResponseDTO> listarDoClienteParaAdmPaginado(
            Long clienteId, int pagina, int tamanho);

    EnderecoResponseDTO criar(EnderecoDTO dto);

    void deletarDoClienteAutenticado(Long enderecoId);
}
