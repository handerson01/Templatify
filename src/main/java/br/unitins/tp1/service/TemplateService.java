package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.dto.TemplateResponseDTO;

public interface TemplateService {
    TemplateResponseDTO findById(Long id);
    List<TemplateResponseDTO> findByNome(String nome);
    List<TemplateResponseDTO> findByDescricao(String descricao);
    List<TemplateResponseDTO> findByCategoria(String categoria);
    List<TemplateResponseDTO> findByFormato(String formato);
    List<TemplateResponseDTO> findByAutor(String autor);
    List<TemplateResponseDTO> findByPreco(BigDecimal preco);
    List<TemplateResponseDTO> findByImagemUrl(String imagemUrl);
    List<TemplateResponseDTO> findAll();
    PaginaResponseDTO<TemplateResponseDTO> findAllPaginado(int pagina, int tamanho);
    PaginaResponseDTO<TemplateResponseDTO> findByNomePaginado(String nome, int pagina, int tamanho);
    PaginaResponseDTO<TemplateResponseDTO> findByDescricaoPaginado(String descricao, int pagina, int tamanho);
    PaginaResponseDTO<TemplateResponseDTO> findByCategoriaPaginado(String categoria, int pagina, int tamanho);
    PaginaResponseDTO<TemplateResponseDTO> findByFormatoPaginado(String formato, int pagina, int tamanho);
    PaginaResponseDTO<TemplateResponseDTO> findByAutorPaginado(String autor, int pagina, int tamanho);
    PaginaResponseDTO<TemplateResponseDTO> findByPrecoPaginado(
            BigDecimal preco, int pagina, int tamanho);
    PaginaResponseDTO<TemplateResponseDTO> findByImagemUrlPaginado(
            String imagemUrl, int pagina, int tamanho);
}
