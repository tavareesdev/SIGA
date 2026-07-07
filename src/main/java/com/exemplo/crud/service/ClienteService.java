package com.exemplo.crud.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exemplo.crud.dto.ClienteDTO;
import com.exemplo.crud.model.Cliente;
import com.exemplo.crud.repository.ClienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Transactional
    public Cliente salvar(ClienteDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setOperacao(dto.getOperacao());
        cliente.setCodigoUnidadeNegocio(dto.getCodigoUnidadeNegocio());
        cliente.setGrupoContas(dto.getGrupoContas());
        cliente.setNomeCliente(dto.getNomeCliente());
        cliente.setCpfCnpj(dto.getCpfCnpj().replaceAll("[^0-9]", ""));
        cliente.setNumeroIdFiscal(dto.getNumeroIdFiscal());
        cliente.setSetorIndustrial(dto.getSetorIndustrial());
        cliente.setEmpresaResponsavel(dto.getEmpresaResponsavel());
        cliente.setInscricaoMunicipal(dto.getInscricaoMunicipal());
        cliente.setEnderecoFiscal(dto.getEnderecoFiscal());
        cliente.setNumero(dto.getNumero());
        cliente.setComplemento(dto.getComplemento());
        cliente.setBairro(dto.getBairro());
        cliente.setCep(dto.getCep().replaceAll("[^0-9]", ""));
        cliente.setCidade(dto.getCidade());
        cliente.setEstado(dto.getEstado().toUpperCase());
        cliente.setPais(dto.getPais());
        cliente.setAtivo(dto.getAtivo());
        cliente.setDataCadastro(LocalDateTime.now());
        cliente.setDataAtualizacao(LocalDateTime.now());

        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente atualizar(@NonNull Long id, ClienteDTO dto) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        cliente.setOperacao(dto.getOperacao());
        cliente.setCodigoUnidadeNegocio(dto.getCodigoUnidadeNegocio());
        cliente.setGrupoContas(dto.getGrupoContas());
        cliente.setNomeCliente(dto.getNomeCliente());

        if (!cliente.getCpfCnpj().equals(dto.getCpfCnpj().replaceAll("[^0-9]", ""))) {
            cliente.setCpfCnpj(dto.getCpfCnpj().replaceAll("[^0-9]", ""));
        }

        cliente.setNumeroIdFiscal(dto.getNumeroIdFiscal());
        cliente.setSetorIndustrial(dto.getSetorIndustrial());
        cliente.setEmpresaResponsavel(dto.getEmpresaResponsavel());
        cliente.setInscricaoMunicipal(dto.getInscricaoMunicipal());
        cliente.setEnderecoFiscal(dto.getEnderecoFiscal());
        cliente.setNumero(dto.getNumero());
        cliente.setComplemento(dto.getComplemento());
        cliente.setBairro(dto.getBairro());
        cliente.setCep(dto.getCep().replaceAll("[^0-9]", ""));
        cliente.setCidade(dto.getCidade());
        cliente.setEstado(dto.getEstado().toUpperCase());
        cliente.setPais(dto.getPais());
        cliente.setAtivo(dto.getAtivo());
        cliente.setDataAtualizacao(LocalDateTime.now());

        return clienteRepository.save(cliente);
    }

    @Transactional
    public void deletar(Long id) {
        clienteRepository.deleteById(id);
    }

    @Transactional
    public void desativar(@NonNull Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
        cliente.setAtivo(false);
        cliente.setDataAtualizacao(LocalDateTime.now());
        clienteRepository.save(cliente);
    }

    public Page<Cliente> listarTodos(Pageable pageable) {
        return clienteRepository.findAll(pageable);
    }

    public Page<Cliente> buscarPorNome(String nome, Pageable pageable) {
        return clienteRepository.findByNomeClienteContainingIgnoreCase(nome, pageable);
    }

    public Page<Cliente> buscarPorTermo(String termo, Pageable pageable) {
        return clienteRepository.buscarPorTermo(termo, pageable);
    }

    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
    }

    public boolean cpfCnpjJaExiste(String cpfCnpj) {
        return clienteRepository.existsByCpfCnpj(cpfCnpj.replaceAll("[^0-9]", ""));
    }
}
