package br.unitins.tp1.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.unitins.tp1.model.Estado;
import br.unitins.tp1.model.Municipio;
import br.unitins.tp1.repository.EstadoRepository;
import br.unitins.tp1.repository.MunicipioRepository;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

@ApplicationScoped
public class LocalidadeBootstrap {

    private static final Logger LOG = Logger.getLogger(LocalidadeBootstrap.class);
    private static final int EXPECTED_ESTADOS = 27;
    private static final int EXPECTED_MUNICIPIOS = 5571;

    @Inject
    EstadoRepository estadoRepository;

    @Inject
    MunicipioRepository municipioRepository;

    @Transactional
    void carregarLocalidades(@Observes StartupEvent event) {
        List<Localidade> localidades = lerLocalidades();
        if (estadoRepository.count() == EXPECTED_ESTADOS
                && municipioRepository.count() == localidades.size()) {
            return;
        }

        Map<Long, Estado> estados = new HashMap<>();
        boolean municipiosExistentes = municipioRepository.count() > 0;
        int municipiosInseridos = 0;

        for (Localidade localidade : localidades) {
            Estado estado = estados.computeIfAbsent(localidade.codigoEstado(), codigo -> obterOuCriarEstado(localidade));
            if (municipiosExistentes && municipioRepository.findByCodigoIbge(localidade.codigoMunicipio()) != null) {
                continue;
            }

            Municipio municipio = new Municipio();
            municipio.setCodigoIbge(localidade.codigoMunicipio());
            municipio.setNome(localidade.nomeMunicipio());
            municipio.setEstado(estado);
            municipioRepository.persist(municipio);
            municipiosInseridos++;
        }

        LOG.infof("Dados de localidades carregados: %d estados e %d municípios novos.",
                estados.size(), municipiosInseridos);
    }

    private Estado obterOuCriarEstado(Localidade localidade) {
        Estado estado = estadoRepository.findByCodigoIbge(localidade.codigoEstado());
        if (estado != null) {
            return estado;
        }

        estado = new Estado();
        estado.setCodigoIbge(localidade.codigoEstado());
        estado.setNome(localidade.nomeEstado());
        estado.setSigla(localidade.siglaEstado());
        estadoRepository.persist(estado);
        return estado;
    }

    private List<Localidade> lerLocalidades() {
        InputStream input = getClass().getResourceAsStream("/localidades-br.csv");
        if (input == null) {
            throw new IllegalStateException("Arquivo de localidades do Brasil não encontrado.");
        }

        List<Localidade> localidades = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (!"municipio_ibge;municipio_nome;estado_ibge;estado_nome;estado_sigla".equals(header)) {
                throw new IllegalStateException("Cabeçalho inválido no arquivo de localidades do Brasil.");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                String[] columns = line.split(";", -1);
                if (columns.length != 5) {
                    throw new IllegalStateException("Registro inválido no arquivo de localidades, linha " + lineNumber + ".");
                }
                try {
                    localidades.add(new Localidade(
                            Long.parseLong(columns[0]),
                            columns[1],
                            Long.parseLong(columns[2]),
                            columns[3],
                            columns[4]));
                } catch (NumberFormatException exception) {
                    throw new IllegalStateException("Código IBGE inválido na linha " + lineNumber + ".", exception);
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível ler o arquivo de localidades do Brasil.", exception);
        }

        long estadosDistintos = localidades.stream().map(Localidade::codigoEstado).distinct().count();
        if (localidades.size() != EXPECTED_MUNICIPIOS || estadosDistintos != EXPECTED_ESTADOS) {
            throw new IllegalStateException("O arquivo de localidades não contém a lista nacional esperada.");
        }
        return localidades;
    }

    private record Localidade(
            Long codigoMunicipio,
            String nomeMunicipio,
            Long codigoEstado,
            String nomeEstado,
            String siglaEstado) {
    }
}
