package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.ListaDesejoItemResponseDTO;

public interface ListaDesejoService {
    List<ListaDesejoItemResponseDTO> listarDoClienteAutenticado();
    PaginaResponseDTO<ListaDesejoItemResponseDTO> listarDoClienteAutenticadoPaginado(
            int pagina, int tamanho);

    void adicionarTemplate(Long templateId);

    void removerTemplate(Long templateId);
}
