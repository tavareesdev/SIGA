package com.exemplo.crud.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.exemplo.crud.model.NotaFiscal;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NotaFiscalRepository extends JpaRepository<NotaFiscal, Long> {

    Optional<NotaFiscal> findByNumero(String numero);

    Page<NotaFiscal> findByClienteId(Long clienteId, Pageable pageable);

    Page<NotaFiscal> findByFaturaId(Long faturaId, Pageable pageable);

    Page<NotaFiscal> findByStatus(String status, Pageable pageable);

    List<NotaFiscal> findByDataProcessamentoBetween(LocalDateTime inicio, LocalDateTime fim);

    @Query("SELECT n FROM NotaFiscal n WHERE n.numero LIKE %:termo% OR n.cliente.nomeCliente LIKE %:termo%")
    Page<NotaFiscal> buscarPorTermo(@Param("termo") String termo, Pageable pageable);

    boolean existsByNumero(String numero);

}