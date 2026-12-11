package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Criador;
import br.unitins.tp1.model.Formato;
import br.unitins.tp1.model.Imagem;
import br.unitins.tp1.model.Precificacao;
import br.unitins.tp1.model.TemplateArquivo;
import br.unitins.tp1.model.TemplateNuvem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TemplateDTOTest {

    @Test
    void buscaIncluiDadosComerciaisEIdentificaTipoNuvem() {
        TemplateNuvem template = templateNuvem();

        TemplateBuscaDTO dto = TemplateBuscaDTO.fromEntity(template);

        assertEquals(41L, dto.id());
        assertEquals("NUVEM", dto.tipo());
        assertEquals("Template cloud", dto.nome());
        assertEquals("Categoria", dto.categoria());
        assertEquals("Autor", dto.autor());
        assertEquals("Formato", dto.formato());
        assertEquals(new BigDecimal("19.90"), dto.valorBase());
        assertEquals("BRL", dto.moeda());
        assertEquals(List.of("https://example.com/image.png"), dto.imagens());
    }

    @Test
    void detalheIncluiDadosEspecificosSemExporUrlDeEntrega() {
        TemplateNuvem template = templateNuvem();

        TemplateDetalheDTO dto = TemplateDetalheDTO.fromEntity(template);

        assertEquals("NUVEM", dto.tipo());
        assertEquals("Canva", dto.plataforma());
        assertEquals(Boolean.TRUE, dto.requerContaPaga());
        assertEquals("https://example.com/image.png", dto.imagens().get(0).url());
        assertNull(dto.tamanhoMb());
    }

    @Test
    void detalheIdentificaTemplateDeArquivoEIncluiSeuTamanho() {
        TemplateArquivo template = new TemplateArquivo();
        template.setId(52L);
        template.setNome("Template arquivo");
        template.setCategoria(categoria());
        template.setAutor(autor());
        template.setFormato(formato());
        template.setPrecificacao(precificacao());
        template.setTamanhoBytes(1_024_000L);

        TemplateDetalheDTO dto = TemplateDetalheDTO.fromEntity(template);
        TemplateArquivoResponseDTO arquivoDto = TemplateArquivoResponseDTO.fromEntity(template);

        assertEquals("ARQUIVO", dto.tipo());
        assertEquals(1_024_000L, dto.tamanhoBytes());
        assertEquals(new BigDecimal("1.02"), dto.tamanhoMb());
        assertEquals(new BigDecimal("1.02"), arquivoDto.tamanhoMb());
        assertNull(dto.plataforma());
        assertNull(dto.requerContaPaga());
    }

    private TemplateNuvem templateNuvem() {
        TemplateNuvem template = new TemplateNuvem();
        template.setId(41L);
        template.setNome("Template cloud");
        template.setCategoria(categoria());
        template.setAutor(autor());
        template.setFormato(formato());
        template.setPrecificacao(precificacao());
        template.setPlataforma("Canva");
        template.setRequerContaPaga(true);
        template.setUrlAcesso("https://example.com/private-access");

        Imagem imagem = new Imagem();
        imagem.setId(73L);
        imagem.setUrl("https://example.com/image.png");
        imagem.setTemplate(template);
        template.setImagens(List.of(imagem));
        return template;
    }

    private Categoria categoria() {
        Categoria categoria = new Categoria();
        categoria.setNome("Categoria");
        return categoria;
    }

    private Criador autor() {
        Criador autor = new Criador();
        autor.setNome("Autor");
        return autor;
    }

    private Formato formato() {
        Formato formato = new Formato();
        formato.setNome("Formato");
        return formato;
    }

    private Precificacao precificacao() {
        Precificacao precificacao = new Precificacao();
        precificacao.setValorBase(new BigDecimal("19.90"));
        precificacao.setMoeda("BRL");
        return precificacao;
    }
}
