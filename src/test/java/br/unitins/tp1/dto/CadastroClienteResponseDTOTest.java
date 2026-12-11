package br.unitins.tp1.dto;

import java.util.EnumSet;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CadastroClienteResponseDTOTest {

    @Test
    void cadastroSimplesRetornaSomenteContratoPublico() {
        Usuario usuario = usuario();

        CadastroClienteResponseDTO dto = CadastroClienteResponseDTO.fromEntity(usuario);

        assertEquals(42L, dto.usuarioId());
        assertEquals("cliente", dto.login());
        assertEquals(EnumSet.of(Perfil.CLIENTE), dto.perfis());
        assertFalse(dto.toString().contains("hash-sensivel"));
        assertFalse(dto.toString().contains("criadorId"));
    }

    @Test
    void cadastroCompletoRetornaDadosPessoaisMasNaoDadosAdministrativos() {
        Usuario usuario = usuario();
        usuario.setNome("Cliente Um");
        usuario.setEmail("cliente@example.com");
        usuario.setTelefone("63999999999");
        usuario.setCpf("52998224725");

        CadastroClienteCompletoResponseDTO dto =
                CadastroClienteCompletoResponseDTO.fromEntity(usuario);

        assertEquals("Cliente Um", dto.nome());
        assertEquals("cliente@example.com", dto.email());
        assertEquals("52998224725", dto.cpf());
        assertFalse(dto.toString().contains("hash-sensivel"));
        assertFalse(dto.toString().contains("status"));
        assertFalse(dto.toString().contains("criadorId"));
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(42L);
        usuario.setLogin("cliente");
        usuario.setSenha("hash-sensivel");
        usuario.setPerfis(EnumSet.of(Perfil.CLIENTE));
        return usuario;
    }
}
