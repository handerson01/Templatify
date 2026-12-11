package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ContaCriada", description = "Identificação e perfis da conta criada; não inclui senha.")
public record UsuarioResponseDTO(Long usuarioId, String login, Set<Perfil> perfis, Long criadorId) {
}
