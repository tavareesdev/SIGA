package com.exemplo.crud.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exemplo.crud.dto.FaturaDTO;
import com.exemplo.crud.model.Cliente;
import com.exemplo.crud.model.Fatura;
import com.exemplo.crud.repository.ClienteRepository;
import com.exemplo.crud.repository.FaturaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FaturaService {

    @Autowired
    private FaturaRepository faturaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Transactional
    public Fatura salvar(FaturaDTO dto) {
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        Fatura fatura = new Fatura();
        fatura.setNumeroFatura(dto.getNumeroFatura());
        fatura.setDataProcessamento(dto.getDataProcessamento());
        fatura.setNumeroBoleto(dto.getNumeroBoleto());
        fatura.setCliente(cliente);
        fatura.setValor(dto.getValor());
        fatura.setDataVencimento(dto.getDataVencimento());
        fatura.setStatus(dto.getStatus() != null ? dto.getStatus() : "PENDENTE");
        fatura.setDescricao(dto.getDescricao());
        fatura.setDataCadastro(LocalDateTime.now());
        fatura.setDataAtualizacao(LocalDateTime.now());

        return faturaRepository.save(fatura);
    }

    @Transactional
    public Fatura atualizar(Long id, FaturaDTO dto) {
        Fatura fatura = faturaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fatura não encontrada"));

        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        fatura.setNumeroFatura(dto.getNumeroFatura());
        fatura.setDataProcessamento(dto.getDataProcessamento());
        fatura.setNumeroBoleto(dto.getNumeroBoleto());
        fatura.setCliente(cliente);
        fatura.setValor(dto.getValor());
        fatura.setDataVencimento(dto.getDataVencimento());
        fatura.setStatus(dto.getStatus());
        fatura.setDescricao(dto.getDescricao());
        fatura.setDataAtualizacao(LocalDateTime.now());

        return faturaRepository.save(fatura);
    }

    @Transactional
    public void deletar(Long id) {
        faturaRepository.deleteById(id);
    }

    @Transactional
    public void atualizarStatus(Long id, String status) {
        Fatura fatura = faturaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fatura não encontrada"));
        fatura.setStatus(status);
        fatura.setDataAtualizacao(LocalDateTime.now());
        faturaRepository.save(fatura);
    }

    public Page<Fatura> listarTodos(Pageable pageable) {
        return faturaRepository.findAll(pageable);
    }

    public Page<Fatura> buscarPorTermo(String termo, Pageable pageable) {
        return faturaRepository.buscarPorTermo(termo, pageable);
    }

    public Page<Fatura> buscarPorCliente(Long clienteId, Pageable pageable) {
        return faturaRepository.findByClienteId(clienteId, pageable);
    }

    public Page<Fatura> buscarPorStatus(String status, Pageable pageable) {
        return faturaRepository.findByStatus(status, pageable);
    }

    public Fatura buscarPorId(Long id) {
        return faturaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fatura não encontrada"));
    }

    public boolean numeroFaturaJaExiste(String numeroFatura) {
        return faturaRepository.existsByNumeroFatura(numeroFatura);
    }

    public long contarPorStatus(String status) {
        return faturaRepository.countByStatus(status);
    }
}
