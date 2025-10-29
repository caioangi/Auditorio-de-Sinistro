package com.seguradora.auditoria.service;

import com.seguradora.auditoria.dto.usuario.UsuarioRequest;
import com.seguradora.auditoria.dto.usuario.UsuarioResponse;
import com.seguradora.auditoria.entity.Usuario;
import com.seguradora.auditoria.entity.enums.PerfilUsuario;
import com.seguradora.auditoria.exception.BusinessException;
import com.seguradora.auditoria.exception.ResourceNotFoundException;
import com.seguradora.auditoria.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> findAll() {
        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioResponse::from)
                .collect(Collectors.toList());
    }

    public List<UsuarioResponse> findAtivos() {
        return usuarioRepository.findByAtivoTrue()
                .stream()
                .map(UsuarioResponse::from)
                .collect(Collectors.toList());
    }

    public UsuarioResponse findById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));
        return UsuarioResponse.from(usuario);
    }

    public UsuarioResponse findByUsername(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + username));
        return UsuarioResponse.from(usuario);
    }

    public List<UsuarioResponse> findByPerfil(PerfilUsuario perfil) {
        return usuarioRepository.findByPerfil(perfil)
                .stream()
                .map(UsuarioResponse::from)
                .collect(Collectors.toList());
    }

    public List<UsuarioResponse> buscarPorTermo(String termo) {
        return usuarioRepository.buscarPorTermo(termo)
                .stream()
                .map(UsuarioResponse::from)
                .collect(Collectors.toList());
    }

    public UsuarioResponse create(UsuarioRequest request) {
        validateUsuarioRequest(request, null);

        Usuario usuario = new Usuario();
        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setUsername(request.getUsername());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setPerfil(request.getPerfil());
        usuario.setCpf(request.getCpf());
        usuario.setTelefone(request.getTelefone());
        usuario.setAtivo(request.getAtivo() != null ? request.getAtivo() : true);

        usuario = usuarioRepository.save(usuario);
        return UsuarioResponse.from(usuario);
    }

    public UsuarioResponse update(Long id, UsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));

        validateUsuarioRequest(request, id);

        usuario.setNome(request.getNome());
        usuario.setEmail(request.getEmail());
        usuario.setUsername(request.getUsername());
        
        // Only update password if provided
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        
        usuario.setPerfil(request.getPerfil());
        usuario.setCpf(request.getCpf());
        usuario.setTelefone(request.getTelefone());
        usuario.setAtivo(request.getAtivo() != null ? request.getAtivo() : usuario.getAtivo());

        usuario = usuarioRepository.save(usuario);
        return UsuarioResponse.from(usuario);
    }

    public void delete(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));
        
        // Soft delete - just deactivate the user
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }

    public void activate(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));
        
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);
    }

    public void changePassword(Long id, String newPassword) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));
        
        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new BusinessException("Nova senha deve ter pelo menos 6 caracteres");
        }
        
        usuario.setPassword(passwordEncoder.encode(newPassword));
        usuarioRepository.save(usuario);
    }

    private void validateUsuarioRequest(UsuarioRequest request, Long excludeId) {
        // Check username uniqueness
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            if (excludeId == null) {
                throw new BusinessException("Username já está em uso: " + request.getUsername());
            } else {
                Usuario existing = usuarioRepository.findByUsername(request.getUsername()).orElse(null);
                if (existing != null && !existing.getId().equals(excludeId)) {
                    throw new BusinessException("Username já está em uso: " + request.getUsername());
                }
            }
        }

        // Check email uniqueness
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            if (excludeId == null) {
                throw new BusinessException("Email já está em uso: " + request.getEmail());
            } else {
                Usuario existing = usuarioRepository.findByEmail(request.getEmail()).orElse(null);
                if (existing != null && !existing.getId().equals(excludeId)) {
                    throw new BusinessException("Email já está em uso: " + request.getEmail());
                }
            }
        }
    }

    // Method to get Usuario entity (for internal use)
    public Usuario getUsuarioEntity(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));
    }

    public Usuario getUsuarioEntityByUsername(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + username));
    }
}