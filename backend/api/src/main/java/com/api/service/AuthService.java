package com.api.service;

import com.api.dto.AuthDtos;
import com.api.model.Curso;
import com.api.model.Usuario;
import com.api.repository.CursoRepository;
import com.api.security.CustomUserDetails;
import com.api.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CursoRepository cursoRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       CursoRepository cursoRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.cursoRepository = cursoRepository;
    }

    public AuthDtos.LoginResponse login(AuthDtos.LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.login().trim(), request.senha())
        );

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        Usuario usuario = principal.getUsuario();
        String token = jwtService.generateToken(usuario);

        return new AuthDtos.LoginResponse(token, "Bearer", toUsuarioLogado(usuario));
    }

    public AuthDtos.UsuarioLogadoResponse toUsuarioLogado(Usuario usuario) {
        String cursoNome = null;
        if (usuario.getCursoId() != null && !usuario.getCursoId().isBlank()) {
            cursoNome = cursoRepository.findById(usuario.getCursoId())
                    .map(Curso::getNome)
                    .orElse(null);
        }
        return new AuthDtos.UsuarioLogadoResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getUsername(),
                usuario.getEmail(),
                usuario.getPerfil(),
                usuario.getRegistroAcademico(),
                usuario.getCursoId(),
                cursoNome,
                usuario.getDepartamento(),
                usuario.getTitulacao()
        );
    }
}
