package br.unitins.tp1.service;

import br.unitins.tp1.model.TemplateArquivo;
import br.unitins.tp1.model.TemplateNuvem;
import br.unitins.tp1.repository.ItemCompraRepository;
import br.unitins.tp1.repository.ListaDesejoRepository;
import br.unitins.tp1.repository.TemplateArquivoRepository;
import br.unitins.tp1.repository.TemplateNuvemRepository;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TemplateCompraDeleteTest {

    @Mock
    TemplateArquivoRepository templateArquivoRepository;

    @Mock
    TemplateNuvemRepository templateNuvemRepository;

    @Mock
    ItemCompraRepository itemCompraRepository;

    @Mock
    ListaDesejoRepository listaDesejoRepository;

    @Mock
    TemplateAccessService accessService;

    @InjectMocks
    TemplateArquivoServiceImpl templateArquivoService;

    @InjectMocks
    TemplateNuvemServiceImpl templateNuvemService;

    @Test
    void naoExcluiTemplateArquivoQueJaFoiComprado() {
        TemplateArquivo template = new TemplateArquivo();
        when(templateArquivoRepository.findById(7L)).thenReturn(template);
        when(itemCompraRepository.existsByTemplate(7L)).thenReturn(true);

        WebApplicationException exception = assertThrows(
                WebApplicationException.class, () -> templateArquivoService.delete(7L));

        assertEquals(409, exception.getResponse().getStatus());
        verify(templateArquivoRepository, never()).delete(template);
    }

    @Test
    void naoExcluiTemplateNuvemQueJaFoiComprado() {
        TemplateNuvem template = new TemplateNuvem();
        when(templateNuvemRepository.findById(8L)).thenReturn(template);
        when(itemCompraRepository.existsByTemplate(8L)).thenReturn(true);

        WebApplicationException exception = assertThrows(
                WebApplicationException.class, () -> templateNuvemService.delete(8L));

        assertEquals(409, exception.getResponse().getStatus());
        verify(templateNuvemRepository, never()).delete(template);
    }

    @Test
    void removeDosDesejosAoExcluirTemplateArquivoNaoComprado() {
        TemplateArquivo template = new TemplateArquivo();
        when(templateArquivoRepository.findById(7L)).thenReturn(template);
        when(itemCompraRepository.existsByTemplate(7L)).thenReturn(false);

        templateArquivoService.delete(7L);

        verify(listaDesejoRepository).deleteByTemplate(7L);
        verify(templateArquivoRepository).delete(template);
    }

    @Test
    void removeDosDesejosAoExcluirTemplateNuvemNaoComprado() {
        TemplateNuvem template = new TemplateNuvem();
        when(templateNuvemRepository.findById(8L)).thenReturn(template);
        when(itemCompraRepository.existsByTemplate(8L)).thenReturn(false);

        templateNuvemService.delete(8L);

        verify(listaDesejoRepository).deleteByTemplate(8L);
        verify(templateNuvemRepository).delete(template);
    }
}
