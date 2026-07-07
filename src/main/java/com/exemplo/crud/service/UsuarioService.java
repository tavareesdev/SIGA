package com.exemplo.crud.service;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exemplo.crud.dto.UsuarioDTO;
import com.exemplo.crud.model.Perfil;
import com.exemplo.crud.model.Usuario;
import com.exemplo.crud.repository.PerfilRepository;
import com.exemplo.crud.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PerfilRepository perfilRepository;

    private PasswordEncoder passwordEncoder;

    @Transactional
    public Usuario salvar(UsuarioDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setSenha(passwordEncoder.encode(dto.getSenha())); // Criptografar senha
        usuario.setCpf(dto.getCpf());
        usuario.setIdade(dto.getIdade());
        usuario.setAtivo(dto.getAtivo());

        // Adicionar perfis
        if (dto.getPerfisIds() != null && !dto.getPerfisIds().isEmpty()) {
            Set<Perfil> perfis = dto.getPerfisIds().stream()
                    .map(id -> perfilRepository.findById(id).orElse(null))
                    .filter(perfil -> perfil != null)
                    .collect(Collectors.toSet());
            usuario.setPerfis(perfis);
        }

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Long id, UsuarioDTO dto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        if (dto.getSenha() != null && !dto.getSenha().isEmpty()) {
            usuario.setSenha(passwordEncoder.encode(dto.getSenha())); // Criptografar nova senha
        }
        usuario.setCpf(dto.getCpf());
        usuario.setIdade(dto.getIdade());
        usuario.setAtivo(dto.getAtivo());

        // Atualizar perfis
        if (dto.getPerfisIds() != null) {
            Set<Perfil> perfis = dto.getPerfisIds().stream()
                    .map(perfilId -> perfilRepository.findById(perfilId).orElse(null))
                    .filter(perfil -> perfil != null)
                    .collect(Collectors.toSet());
            usuario.setPerfis(perfis);
        }

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void deletar(Long id) {
        usuarioRepository.deleteById(id);
    }

    @Transactional
    public void desativar(@NonNull Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }

    public Page<Usuario> listarTodos(@NonNull Pageable pageable) {
        return usuarioRepository.findAll(pageable);
    }

    public Page<Usuario> buscarPorNome(String nome, Pageable pageable) {
        return usuarioRepository.findByNomeContainingIgnoreCase(nome, pageable);
    }

    public Page<Usuario> buscarPorTermo(String termo, Pageable pageable) {
        return usuarioRepository.buscarPorTermo(termo, pageable);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public boolean emailJaExiste(String email) {
        return usuarioRepository.existsByEmail(email);
    }
}
