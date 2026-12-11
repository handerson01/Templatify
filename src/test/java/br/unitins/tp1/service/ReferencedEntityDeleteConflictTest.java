package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.unitins.tp1.model.Formato;
import br.unitins.tp1.model.Precificacao;
import br.unitins.tp1.repository.FormatoRepository;
import br.unitins.tp1.repository.PrecificacaoRepository;
import br.unitins.tp1.repository.TemplateRepository;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReferencedEntityDeleteConflictTest {

    @Mock
    FormatoRepository formatoRepository;

    @Mock
    PrecificacaoRepository precificacaoRepository;

    @Mock
    TemplateRepository templateRepository;

    @InjectMocks
    FormatoServiceImpl formatoService;

    @InjectMocks
    PrecificacaoServiceImpl precificacaoService;

    @Test
    void formatoVinculadoRetornaConflitoEPermaneceNoBanco() {
        Formato formato = new Formato();
        formato.setId(7L);
        when(formatoRepository.findById(7L)).thenReturn(formato);
        when(templateRepository.count("formato.id", 7L)).thenReturn(1L);

        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> formatoService.delete(7L));

        assertEquals(409, exception.getResponse().getStatus());
        verify(formatoRepository, never()).delete(formato);
    }

    @Test
    void precificacaoVinculadaRetornaConflitoEPermaneceNoBanco() {
        Precificacao precificacao = new Precificacao();
        precificacao.setId(9L);
        when(precificacaoRepository.findById(9L)).thenReturn(precificacao);
        when(templateRepository.count("precificacao.id", 9L)).thenReturn(1L);

        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> precificacaoService.delete(9L));

        assertEquals(409, exception.getResponse().getStatus());
        verify(precificacaoRepository, never()).delete(precificacao);
    }
}
