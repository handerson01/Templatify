package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Estado;
import br.unitins.tp1.model.Municipio;
import br.unitins.tp1.repository.EstadoRepository;
import br.unitins.tp1.repository.MunicipioRepository;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MunicipioServiceTest {

    @Mock
    MunicipioRepository municipioRepository;

    @Mock
    EstadoRepository estadoRepository;

    @InjectMocks
    MunicipioServiceImpl service;

    @Test
    void listaMunicipiosDoEstadoSelecionado() {
        Estado estado = new Estado();
        estado.setId(7L);
        List<Municipio> municipios = List.of(new Municipio());
        when(estadoRepository.findById(7L)).thenReturn(estado);
        when(municipioRepository.findByEstado(7L)).thenReturn(municipios);

        assertEquals(municipios, service.listarPorEstado(7L));
        verify(municipioRepository).findByEstado(7L);
    }

    @Test
    void rejeitaBuscaSemEstado() {
        assertThrows(BadRequestException.class, () -> service.listarPorEstado(null));
    }

    @Test
    void rejeitaEstadoInexistente() {
        when(estadoRepository.findById(999L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.listarPorEstado(999L));
    }
}
