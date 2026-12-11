package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.Municipio;

public interface MunicipioService {
    List<Municipio> listarPorEstado(Long estadoId);
    PaginaResponseDTO<Municipio> listarPorEstadoPaginado(
            Long estadoId, int pagina, int tamanho);
}
