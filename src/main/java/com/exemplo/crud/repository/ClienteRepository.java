package com.exemplo.crud.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.exemplo.crud.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCpfCnpj(String cpfCnpj);

    Page<Cliente> findByNomeClienteContainingIgnoreCase(String nomeCliente, Pageable pageable);

    Page<Cliente> findByAtivoTrue(Pageable pageable);

    @Query("SELECT c FROM Cliente c WHERE c.nomeCliente LIKE %:termo% OR c.cpfCnpj LIKE %:termo% OR c.cidade LIKE %:termo%")
    Page<Cliente> buscarPorTermo(@Param("termo") String termo, Pageable pageable);

    boolean existsByCpfCnpj(String cpfCnpj);
}
