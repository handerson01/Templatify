package br.unitins.tp1.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.RecuperacaoSenhaResponseDTO;
import br.unitins.tp1.model.StatusConta;
import br.unitins.tp1.model.TokenRecuperacaoSenha;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.TokenRecuperacaoSenhaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class RecuperacaoSenhaService {

    private static final Duration VALIDADE_TOKEN = Duration.ofMinutes(15);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String MENSAGEM_SOLICITACAO =
            "Se existir uma conta ativa associada ao e-mail, a recuperação poderá continuar.";

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    TokenRecuperacaoSenhaRepository tokenRepository;

    @Inject
    DevRecoveryTokenExposure devRecoveryTokenExposure;

    @Transactional
    public void alterarSenha(AlterarSenhaDTO dto) {
        Usuario usuario = usuarioAutenticadoService.obter();
        if (!Usuario.validarSenha(dto.senhaAtual(), usuario.getSenha())) {
            throw new BadRequestException("A senha atual está incorreta.");
        }
        if (Usuario.validarSenha(dto.novaSenha(), usuario.getSenha())) {
            throw new BadRequestException("A nova senha deve ser diferente da senha atual.");
        }

        usuario.setSenha(Usuario.gerarHash(dto.novaSenha()));
        tokenRepository.invalidarPendentesDoUsuario(usuario.getId(), LocalDateTime.now());
    }

    @Transactional
    public RecuperacaoSenhaResponseDTO solicitarRecuperacao(String email) {
        if (!devRecoveryTokenExposure.isDevelopmentMode()) {
            throw new WebApplicationException(
                    "A recuperação de senha por e-mail não está configurada neste ambiente.",
                    Response.Status.NOT_IMPLEMENTED);
        }

        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        Optional<Usuario> usuarioOpcional = usuarioRepository.findByEmail(emailNormalizado);
        if (usuarioOpcional.isEmpty() || usuarioOpcional.get().getStatus() != StatusConta.ATIVA) {
            return new RecuperacaoSenhaResponseDTO(MENSAGEM_SOLICITACAO, null, null);
        }

        Usuario usuario = usuarioOpcional.get();
        LocalDateTime agora = LocalDateTime.now();
        String token = gerarToken();
        LocalDateTime expiraEm = agora.plus(VALIDADE_TOKEN);

        tokenRepository.invalidarPendentesDoUsuario(usuario.getId(), agora);

        TokenRecuperacaoSenha tokenPersistido = new TokenRecuperacaoSenha();
        tokenPersistido.setUsuario(usuario);
        tokenPersistido.setTokenHash(hashToken(token));
        tokenPersistido.setCriadoEm(agora);
        tokenPersistido.setExpiraEm(expiraEm);
        tokenRepository.persist(tokenPersistido);

        return new RecuperacaoSenhaResponseDTO(MENSAGEM_SOLICITACAO, token, expiraEm);
    }

    @Transactional
    public void redefinirSenha(String token, String novaSenha) {
        String tokenHash = hashToken(token);
        TokenRecuperacaoSenha tokenPersistido = tokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BadRequestException("Token de recuperação inválido ou expirado."));

        LocalDateTime agora = LocalDateTime.now();
        Usuario usuario = tokenPersistido.getUsuario();
        if (tokenPersistido.getUsadoEm() != null
                || !tokenPersistido.getExpiraEm().isAfter(agora)
                || usuario.getStatus() != StatusConta.ATIVA) {
            throw new BadRequestException("Token de recuperação inválido ou expirado.");
        }
        if (tokenRepository.consumirSeDisponivel(tokenHash, agora) != 1) {
            throw new BadRequestException("Token de recuperação inválido ou expirado.");
        }

        usuario.setSenha(Usuario.gerarHash(novaSenha));
        tokenPersistido.setUsadoEm(agora);
        tokenRepository.invalidarPendentesDoUsuario(usuario.getId(), agora);
        usuarioRepository.persist(usuario);
    }

    private String gerarToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 não está disponível.", exception);
        }
    }
}
