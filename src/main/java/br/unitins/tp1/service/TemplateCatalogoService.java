package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.TemplateBuscaDTO;
import br.unitins.tp1.dto.TemplateDetalheDTO;

public interface TemplateCatalogoService {
    List<TemplateBuscaDTO> buscar(String nome);
    TemplateDetalheDTO buscarPorId(Long id);
}
