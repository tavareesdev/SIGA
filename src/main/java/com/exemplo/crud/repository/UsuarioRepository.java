package com.exemplo.crud.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.exemplo.crud.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    Page<Usuario> findByNomeContainingIgnoreCase(String nome, Pageable pageable);

    Page<Usuario> findByAtivoTrue(Pageable pageable);

    @Query("SELECT u FROM Usuario u WHERE u.nome LIKE %:termo% OR u.email LIKE %:termo%")
    Page<Usuario> buscarPorTermo(@Param("termo") String termo, Pageable pageable);

    boolean existsByEmail(String email);
}
