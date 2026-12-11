package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.TemplateBuscaDTO;
import br.unitins.tp1.dto.TemplateDetalheDTO;

public interface TemplateCatalogoService {
    List<TemplateBuscaDTO> buscar(String nome);
    PaginaResponseDTO<TemplateBuscaDTO> buscarPaginado(
            String nome, int pagina, int tamanho);
    TemplateDetalheDTO buscarPorId(Long id);
}
