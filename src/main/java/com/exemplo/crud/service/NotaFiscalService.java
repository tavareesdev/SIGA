package com.exemplo.crud.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exemplo.crud.dto.NotaFiscalDTO;
import com.exemplo.crud.model.Cliente;
import com.exemplo.crud.model.Fatura;
import com.exemplo.crud.model.NotaFiscal;
import com.exemplo.crud.repository.ClienteRepository;
import com.exemplo.crud.repository.FaturaRepository;
import com.exemplo.crud.repository.NotaFiscalRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotaFiscalService {

    @Autowired
    private NotaFiscalRepository notaFiscalRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private FaturaRepository faturaRepository;

    @Transactional
    public NotaFiscal salvar(NotaFiscalDTO dto) {
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        NotaFiscal notaFiscal = new NotaFiscal();
        notaFiscal.setNumero(dto.getNumero());
        notaFiscal.setDataProcessamento(dto.getDataProcessamento());
        notaFiscal.setValor(dto.getValor());
        notaFiscal.setCliente(cliente);
        notaFiscal.setNumeroSerie(dto.getNumeroSerie());
        notaFiscal.setChaveAcesso(dto.getChaveAcesso());
        notaFiscal.setDataEmissao(dto.getDataEmissao() != null ? dto.getDataEmissao() : dto.getDataProcessamento());
        notaFiscal.setNaturezaOperacao(dto.getNaturezaOperacao());
        notaFiscal.setTipo(dto.getTipo() != null ? dto.getTipo() : "SAIDA");
        notaFiscal.setStatus(dto.getStatus() != null ? dto.getStatus() : "EMITIDA");
        notaFiscal.setDescricao(dto.getDescricao());
        notaFiscal.setDataCadastro(LocalDateTime.now());
        notaFiscal.setDataAtualizacao(LocalDateTime.now());

        if (dto.getFaturaId() != null) {
            Fatura fatura = faturaRepository.findById(dto.getFaturaId())
                    .orElse(null);
            notaFiscal.setFatura(fatura);
        }

        return notaFiscalRepository.save(notaFiscal);
    }

    @Transactional
    public NotaFiscal atualizar(Long id, NotaFiscalDTO dto) {
        NotaFiscal notaFiscal = notaFiscalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nota fiscal não encontrada"));

        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        notaFiscal.setNumero(dto.getNumero());
        notaFiscal.setDataProcessamento(dto.getDataProcessamento());
        notaFiscal.setValor(dto.getValor());
        notaFiscal.setCliente(cliente);
        notaFiscal.setNumeroSerie(dto.getNumeroSerie());
        notaFiscal.setChaveAcesso(dto.getChaveAcesso());
        notaFiscal.setDataEmissao(dto.getDataEmissao());
        notaFiscal.setNaturezaOperacao(dto.getNaturezaOperacao());
        notaFiscal.setTipo(dto.getTipo());
        notaFiscal.setStatus(dto.getStatus());
        notaFiscal.setDescricao(dto.getDescricao());
        notaFiscal.setDataAtualizacao(LocalDateTime.now());

        if (dto.getFaturaId() != null) {
            Fatura fatura = faturaRepository.findById(dto.getFaturaId())
                    .orElse(null);
            notaFiscal.setFatura(fatura);
        } else {
            notaFiscal.setFatura(null);
        }

        return notaFiscalRepository.save(notaFiscal);
    }

    @Transactional
    public void deletar(Long id) {
        notaFiscalRepository.deleteById(id);
    }

    @Transactional
    public void atualizarStatus(Long id, String status) {
        NotaFiscal notaFiscal = notaFiscalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nota fiscal não encontrada"));
        notaFiscal.setStatus(status);
        notaFiscal.setDataAtualizacao(LocalDateTime.now());
        notaFiscalRepository.save(notaFiscal);
    }

    @Transactional
    public void cancelar(Long id) {
        atualizarStatus(id, "CANCELADA");
    }

    public Page<NotaFiscal> listarTodos(Pageable pageable) {
        return notaFiscalRepository.findAll(pageable);
    }

    public Page<NotaFiscal> buscarPorTermo(String termo, Pageable pageable) {
        return notaFiscalRepository.buscarPorTermo(termo, pageable);
    }

    public Page<NotaFiscal> buscarPorCliente(Long clienteId, Pageable pageable) {
        return notaFiscalRepository.findByClienteId(clienteId, pageable);
    }

    public Page<NotaFiscal> buscarPorStatus(String status, Pageable pageable) {
        return notaFiscalRepository.findByStatus(status, pageable);
    }

    public NotaFiscal buscarPorId(Long id) {
        return notaFiscalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nota fiscal não encontrada"));
    }

    public boolean numeroJaExiste(String numero) {
        return notaFiscalRepository.existsByNumero(numero);
    }

}