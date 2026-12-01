package lanchonete.demo.controller;

import lanchonete.demo.database.model.Role;
import lanchonete.demo.database.model.Usuario;
import lanchonete.demo.database.repository.UsuarioRepository;
import lanchonete.demo.dto.LoginDTO;
import lanchonete.demo.dto.RegistroUsuarioDTO;
import lanchonete.demo.dto.TokenResponseDTO;
import lanchonete.demo.security.TokenProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;

    public AuthController(AuthenticationManager authenticationManager,
                          UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          TokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/registrar")
    public ResponseEntity<String> registrar(@RequestBody RegistroUsuarioDTO dto) {
        if (usuarioRepository.existsByLogin(dto.getLogin())) {
            return ResponseEntity.badRequest().body("Este login já está em uso.");
        }

        Role perfil = (dto.getRole() != null) ? dto.getRole() : Role.ATENDENTE;
        String senhaCriptografada = passwordEncoder.encode(dto.getSenha());

        Usuario novoUsuario = new Usuario(dto.getLogin(), senhaCriptografada, perfil);
        usuarioRepository.save(novoUsuario);

        return ResponseEntity.status(HttpStatus.CREATED).body("Usuário cadastrado com sucesso!");
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@RequestBody LoginDTO dto) {
        var credenciais = new UsernamePasswordAuthenticationToken(dto.getLogin(), dto.getSenha());
        var autenticacao = authenticationManager.authenticate(credenciais);

        Usuario usuarioAutenticado = (Usuario) autenticacao.getPrincipal();
        String token = tokenProvider.gerarToken(usuarioAutenticado);

        return ResponseEntity.ok(new TokenResponseDTO(token));
    }

    @GetMapping("/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    public List<?> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(u -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", u.getId());
                    item.put("login", u.getLogin());
                    item.put("role", u.getRole());
                    item.put("ativo", u.isAtivo());
                    return item;
                })
                .toList();
    }

    @PatchMapping("/usuarios/{id}/desativar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> desativarUsuario(@PathVariable Long id, Authentication authentication) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + id));

        if (usuario.getLogin().equals(authentication.getName())) {
            return ResponseEntity.badRequest().body("Você não pode desativar o seu próprio usuário.");
        }

        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
        return ResponseEntity.ok("Acesso do funcionário '" + usuario.getLogin() + "' revogado com sucesso.");
    }

    @PatchMapping("/usuarios/{id}/ativar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> ativarUsuario(@PathVariable Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + id));

        usuario.setAtivo(true);
        usuarioRepository.save(usuario);
        return ResponseEntity.ok("Acesso do funcionário '" + usuario.getLogin() + "' reativado com sucesso.");
    }
}