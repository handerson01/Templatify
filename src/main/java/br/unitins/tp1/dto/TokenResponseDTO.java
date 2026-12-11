package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "SessaoAutenticada", description = "Token e identificação da conta autenticada.")
public record TokenResponseDTO(String token, String login, Set<Perfil> perfis, Long usuarioId) {
}
