package com.exemplo.crud.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.exemplo.crud.model.Fatura;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FaturaRepository extends JpaRepository<Fatura, Long> {

    Optional<Fatura> findByNumeroFatura(String numeroFatura);

    Page<Fatura> findByClienteId(Long clienteId, Pageable pageable);

    Page<Fatura> findByStatus(String status, Pageable pageable);

    List<Fatura> findByDataVencimentoBeforeAndStatusNot(LocalDateTime data, String status);

    @Query("SELECT f FROM Fatura f WHERE f.numeroFatura LIKE %:termo% OR f.numeroBoleto LIKE %:termo% OR f.cliente.nomeCliente LIKE %:termo%")
    Page<Fatura> buscarPorTermo(@Param("termo") String termo, Pageable pageable);

    boolean existsByNumeroFatura(String numeroFatura);

    long countByStatus(String status);
}
