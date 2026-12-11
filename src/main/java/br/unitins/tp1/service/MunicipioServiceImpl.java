package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.PaginaResponseDTO;
import br.unitins.tp1.model.Municipio;
import br.unitins.tp1.repository.EstadoRepository;
import br.unitins.tp1.repository.MunicipioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class MunicipioServiceImpl implements MunicipioService {

    @Inject
    MunicipioRepository repository;

    @Inject
    EstadoRepository estadoRepository;

    @Override
    public List<Municipio> listarPorEstado(Long estadoId) {
        if (estadoId == null) {
            throw new BadRequestException("Informe o estado para buscar os municípios.");
        }
        if (estadoRepository.findById(estadoId) == null) {
            throw new NotFoundException("Estado não encontrado.");
        }
        return repository.findByEstado(estadoId);
    }

    @Override
    public PaginaResponseDTO<Municipio> listarPorEstadoPaginado(
            Long estadoId, int pagina, int tamanho) {
        if (estadoId == null) {
            throw new BadRequestException("Informe o estado para buscar os municípios.");
        }
        if (estadoRepository.findById(estadoId) == null) {
            throw new NotFoundException("Estado não encontrado.");
        }
        return repository.findByEstadoPaginado(estadoId, pagina, tamanho);
    }
}
