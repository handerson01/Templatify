package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record CriarUsuarioDTO(
        @NotBlank @Size(max = 100) String login,
        @NotBlank @Size(min = 8, max = 72) String senha,
        @NotEmpty Set<Perfil> perfis,
        Long criadorId) {
}
