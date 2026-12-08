package com.api.service;

import com.api.dto.UsuarioDtos;
import com.api.exception.BusinessException;
import com.api.exception.ResourceNotFoundException;
import com.api.model.Curso;
import com.api.model.Usuario;
import com.api.model.enums.PerfilUsuario;
import com.api.repository.CursoRepository;
import com.api.repository.DisciplinaRepository;
import com.api.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          CursoRepository cursoRepository,
                          DisciplinaRepository disciplinaRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioDtos.UsuarioResponse> listarPorPerfil(PerfilUsuario perfil) {
        Map<String, String> cursosMap = cursoRepository.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome, (a, b) -> a));

        return usuarioRepository.findByPerfilOrderByNomeAsc(perfil).stream()
                .map(u -> toResponse(u, cursosMap))
                .toList();
    }

    public UsuarioDtos.UsuarioResponse criar(UsuarioDtos.UsuarioCreateRequest request, PerfilUsuario perfil) {
        String username = request.username().trim().toLowerCase();
        String email = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByUsernameIgnoreCase(username)) {
            throw new BusinessException("Já existe um usuário cadastrado com o username '" + username + "'.");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Já existe um usuário cadastrado com o e-mail '" + email + "'.");
        }

        if (perfil == PerfilUsuario.ALUNO && request.cursoId() != null && !request.cursoId().isBlank()) {
            if (!cursoRepository.existsById(request.cursoId())) {
                throw new ResourceNotFoundException("Curso informado não encontrado.");
            }
        }

        Usuario usuario = new Usuario(
                request.nome().trim(),
                username,
                email,
                passwordEncoder.encode(request.senha()),
                perfil
        );
        usuario.setRegistroAcademico(trimOrNull(request.registroAcademico()));
        usuario.setCursoId(perfil == PerfilUsuario.ALUNO ? trimOrNull(request.cursoId()) : null);
        usuario.setDepartamento(perfil == PerfilUsuario.PROFESSOR ? trimOrNull(request.departamento()) : null);
        usuario.setTitulacao(perfil == PerfilUsuario.PROFESSOR ? trimOrNull(request.titulacao()) : null);

        Usuario salvo = usuarioRepository.save(usuario);
        return toResponse(salvo, Map.of());
    }

    public UsuarioDtos.UsuarioResponse atualizar(String id, UsuarioDtos.UsuarioUpdateRequest request, PerfilUsuario perfilEsperado) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));

        if (usuario.getPerfil() != perfilEsperado) {
            throw new BusinessException("O usuário informado não pertence ao perfil " + perfilEsperado + ".");
        }

        String novoUsername = request.username().trim().toLowerCase();
        String novoEmail = request.email().trim().toLowerCase();

        if (!usuario.getUsername().equalsIgnoreCase(novoUsername)
                && usuarioRepository.existsByUsernameIgnoreCase(novoUsername)) {
            throw new BusinessException("Já existe outro usuário com o username '" + novoUsername + "'.");
        }
        if (!usuario.getEmail().equalsIgnoreCase(novoEmail)
                && usuarioRepository.existsByEmailIgnoreCase(novoEmail)) {
            throw new BusinessException("Já existe outro usuário com o e-mail '" + novoEmail + "'.");
        }

        if (perfilEsperado == PerfilUsuario.ALUNO && request.cursoId() != null && !request.cursoId().isBlank()) {
            if (!cursoRepository.existsById(request.cursoId())) {
                throw new ResourceNotFoundException("Curso informado não encontrado.");
            }
        }

        usuario.setNome(request.nome().trim());
        usuario.setUsername(novoUsername);
        usuario.setEmail(novoEmail);
        if (request.senha() != null && !request.senha().isBlank()) {
            if (request.senha().length() < 6) {
                throw new BusinessException("A nova senha deve ter pelo menos 6 caracteres.");
            }
            usuario.setSenhaHash(passwordEncoder.encode(request.senha()));
        }
        usuario.setRegistroAcademico(trimOrNull(request.registroAcademico()));
        if (perfilEsperado == PerfilUsuario.ALUNO) {
            usuario.setCursoId(trimOrNull(request.cursoId()));
        } else if (perfilEsperado == PerfilUsuario.PROFESSOR) {
            usuario.setDepartamento(trimOrNull(request.departamento()));
            usuario.setTitulacao(trimOrNull(request.titulacao()));
        }
        if (request.ativo() != null) {
            usuario.setAtivo(request.ativo());
        }

        Usuario salvo = usuarioRepository.save(usuario);
        return toResponse(salvo, Map.of());
    }

    public void excluir(String id, PerfilUsuario perfilEsperado) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        if (usuario.getPerfil() != perfilEsperado) {
            throw new BusinessException("O usuário informado não pertence ao perfil " + perfilEsperado + ".");
        }
        if (perfilEsperado == PerfilUsuario.PROFESSOR
                && !disciplinaRepository.findByProfessorIdOrderBySemestreDescCodigoAsc(id).isEmpty()) {
            throw new BusinessException("Não é possível excluir um professor vinculado a disciplinas. Reatribua as disciplinas primeiro.");
        }
        usuarioRepository.delete(usuario);
    }

    private UsuarioDtos.UsuarioResponse toResponse(Usuario u, Map<String, String> cursosMap) {
        String cursoNome = null;
        if (u.getCursoId() != null && !u.getCursoId().isBlank()) {
            cursoNome = cursosMap.containsKey(u.getCursoId())
                    ? cursosMap.get(u.getCursoId())
                    : cursoRepository.findById(u.getCursoId()).map(Curso::getNome).orElse(null);
        }
        return new UsuarioDtos.UsuarioResponse(
                u.getId(),
                u.getNome(),
                u.getUsername(),
                u.getEmail(),
                u.getPerfil(),
                u.getRegistroAcademico(),
                u.getCursoId(),
                cursoNome,
                u.getDepartamento(),
                u.getTitulacao(),
                u.isAtivo(),
                u.getCriadoEm()
        );
    }

    private String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
