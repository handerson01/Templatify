package br.unitins.tp1.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.Optional;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.RecuperacaoSenhaResponseDTO;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.TokenRecuperacaoSenha;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.TokenRecuperacaoSenhaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecuperacaoSenhaServiceTest {

    @Mock
    UsuarioAutenticadoService usuarioAutenticadoService;

    @Mock
    UsuarioRepository usuarioRepository;

    @Mock
    TokenRecuperacaoSenhaRepository tokenRepository;

    @Mock
    DevRecoveryTokenExposure devRecoveryTokenExposure;

    @InjectMocks
    RecuperacaoSenhaService service;

    @Test
    void alterarSenhaVerificaSenhaAtualEGravaNovoHash() {
        Usuario usuario = usuarioAtivo(42L);
        usuario.setSenha(Usuario.gerarHash("senha-antiga-123"));
        when(usuarioAutenticadoService.obter()).thenReturn(usuario);

        service.alterarSenha(new AlterarSenhaDTO("senha-antiga-123", "senha-nova-456"));

        assertTrueSenha("senha-nova-456", usuario.getSenha());
        verify(tokenRepository).invalidarPendentesDoUsuario(eq(42L), any(LocalDateTime.class));
    }

    @Test
    void alterarSenhaRejeitaSenhaAtualIncorreta() {
        Usuario usuario = usuarioAtivo(42L);
        usuario.setSenha(Usuario.gerarHash("senha-antiga-123"));
        when(usuarioAutenticadoService.obter()).thenReturn(usuario);

        assertThrows(BadRequestException.class,
                () -> service.alterarSenha(new AlterarSenhaDTO("senha-errada", "senha-nova-456")));
    }

    @Test
    void solicitarRecuperacaoEmDevRetornaTokenMasPersisteSomenteHash() throws NoSuchAlgorithmException {
        Usuario usuario = usuarioAtivo(42L);
        usuario.setEmail("pessoa@example.com");
        when(devRecoveryTokenExposure.isDevelopmentMode()).thenReturn(true);
        when(usuarioRepository.findByEmail("pessoa@example.com")).thenReturn(Optional.of(usuario));

        RecuperacaoSenhaResponseDTO response = service.solicitarRecuperacao(" Pessoa@Example.com ");

        ArgumentCaptor<TokenRecuperacaoSenha> captor = ArgumentCaptor.forClass(TokenRecuperacaoSenha.class);
        verify(tokenRepository).persist(captor.capture());
        TokenRecuperacaoSenha persisted = captor.getValue();
        assertEquals(42L, persisted.getUsuario().getId());
        assertEquals(hash(response.tokenDev()), persisted.getTokenHash());
        assertFalse(response.tokenDev().equals(persisted.getTokenHash()));
        assertEquals(Duration.ofMinutes(15),
                Duration.between(persisted.getCriadoEm(), persisted.getExpiraEm()));
        assertEquals("Se existir uma conta ativa associada ao e-mail, a recuperação poderá continuar.",
                response.mensagem());
        assertNotNull(response.expiraEm());
    }

    @Test
    void solicitarRecuperacaoParaEmailDesconhecidoRetornaRespostaGenericaSemToken() {
        when(devRecoveryTokenExposure.isDevelopmentMode()).thenReturn(true);
        when(usuarioRepository.findByEmail("inexistente@example.com")).thenReturn(Optional.empty());

        RecuperacaoSenhaResponseDTO response = service.solicitarRecuperacao("inexistente@example.com");

        assertNull(response.tokenDev());
        assertNull(response.expiraEm());
        verify(tokenRepository, never()).persist(any(TokenRecuperacaoSenha.class));
    }

    @Test
    void naoExpõeTokenDeRecuperacaoForaDoPerfilDev() {
        when(devRecoveryTokenExposure.isDevelopmentMode()).thenReturn(false);

        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> service.solicitarRecuperacao("pessoa@example.com"));

        assertEquals(501, exception.getResponse().getStatus());
        verify(usuarioRepository, never()).findByEmail(any(String.class));
    }

    @Test
    void confirmarRecuperacaoConsomeTokenEAtualizaSenha() throws NoSuchAlgorithmException {
        String rawToken = "token-dev-de-teste";
        Usuario usuario = usuarioAtivo(42L);
        usuario.setSenha(Usuario.gerarHash("senha-antiga-123"));
        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
        token.setUsuario(usuario);
        token.setTokenHash(hash(rawToken));
        token.setCriadoEm(LocalDateTime.now().minusMinutes(1));
        token.setExpiraEm(LocalDateTime.now().plusMinutes(14));
        when(tokenRepository.findByTokenHash(hash(rawToken))).thenReturn(Optional.of(token));
        when(tokenRepository.consumirSeDisponivel(eq(hash(rawToken)), any(LocalDateTime.class))).thenReturn(1);

        service.redefinirSenha(rawToken, "senha-nova-456");

        assertTrueSenha("senha-nova-456", usuario.getSenha());
        assertNotNull(token.getUsadoEm());
        verify(tokenRepository).invalidarPendentesDoUsuario(eq(42L), any(LocalDateTime.class));
    }

    @Test
    void naoPermiteReutilizarTokenConsumido() throws NoSuchAlgorithmException {
        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
        token.setUsuario(usuarioAtivo(42L));
        token.setTokenHash(hash("token-usado"));
        token.setExpiraEm(LocalDateTime.now().plusMinutes(10));
        token.setUsadoEm(LocalDateTime.now().minusSeconds(1));
        when(tokenRepository.findByTokenHash(hash("token-usado"))).thenReturn(Optional.of(token));

        assertThrows(BadRequestException.class,
                () -> service.redefinirSenha("token-usado", "senha-nova-456"));
    }

    @Test
    void naoPermiteTokenExpirado() throws NoSuchAlgorithmException {
        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
        token.setUsuario(usuarioAtivo(42L));
        token.setTokenHash(hash("token-expirado"));
        token.setExpiraEm(LocalDateTime.now().minusSeconds(1));
        when(tokenRepository.findByTokenHash(hash("token-expirado"))).thenReturn(Optional.of(token));

        assertThrows(BadRequestException.class,
                () -> service.redefinirSenha("token-expirado", "senha-nova-456"));
    }

    @Test
    void naoRedefineSenhaSeTokenJaFoiConsumidoEmOutraRequisicao() throws NoSuchAlgorithmException {
        String rawToken = "token-consumido-concorrente";
        Usuario usuario = usuarioAtivo(42L);
        usuario.setSenha(Usuario.gerarHash("senha-antiga-123"));
        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
        token.setUsuario(usuario);
        token.setTokenHash(hash(rawToken));
        token.setExpiraEm(LocalDateTime.now().plusMinutes(10));
        when(tokenRepository.findByTokenHash(hash(rawToken))).thenReturn(Optional.of(token));
        when(tokenRepository.consumirSeDisponivel(eq(hash(rawToken)), any(LocalDateTime.class))).thenReturn(0);

        assertThrows(BadRequestException.class,
                () -> service.redefinirSenha(rawToken, "senha-nova-456"));
        assertTrueSenha("senha-antiga-123", usuario.getSenha());
    }

    private Usuario usuarioAtivo(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setStatus(StatusConta.ATIVA);
        usuario.setPerfis(EnumSet.of(Perfil.CLIENTE));
        return usuario;
    }

    private static String hash(String token) throws NoSuchAlgorithmException {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }

    private static void assertTrueSenha(String raw, String hashed) {
        org.junit.jupiter.api.Assertions.assertTrue(Usuario.validarSenha(raw, hashed));
    }

}
