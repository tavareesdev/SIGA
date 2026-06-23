package com.exemplo.crud.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class ClienteDTO {

    private Long id;

    @NotBlank(message = "Operação é obrigatória")
    private String operacao;

    @NotBlank(message = "Código da Unidade de Negócio é obrigatório")
    private String codigoUnidadeNegocio;

    @NotBlank(message = "Grupo de Contas é obrigatório")
    private String grupoContas;

    @NotBlank(message = "Nome do Cliente é obrigatório")
    @Size(min = 3, max = 200, message = "Nome deve ter entre 3 e 200 caracteres")
    private String nomeCliente;

    @NotBlank(message = "CPF/CNPJ é obrigatório")
    @Pattern(regexp = "^(\\d{11}|\\d{14})$", message = "CPF deve ter 11 dígitos ou CNPJ 14 dígitos")
    private String cpfCnpj;

    private String numeroIdFiscal;

    private String setorIndustrial;

    @NotBlank(message = "Empresa Responsável é obrigatória")
    private String empresaResponsavel;

    private String inscricaoMunicipal;

    @NotBlank(message = "Endereço Fiscal é obrigatório")
    private String enderecoFiscal;

    private String numero;

    private String complemento;

    @NotBlank(message = "Bairro é obrigatório")
    private String bairro;

    @NotBlank(message = "CEP é obrigatório")
    @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP inválido")
    private String cep;

    @NotBlank(message = "Cidade é obrigatória")
    private String cidade;

    @NotBlank(message = "Estado é obrigatório")
    @Size(min = 2, max = 2, message = "Estado deve ter 2 caracteres")
    private String estado;

    @NotBlank(message = "País é obrigatório")
    private String pais;

    private Boolean ativo = true;
    private LocalDateTime dataCadastro;
    private LocalDateTime dataAtualizacao;

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOperacao() {
        return operacao;
    }

    public void setOperacao(String operacao) {
        this.operacao = operacao;
    }

    public String getCodigoUnidadeNegocio() {
        return codigoUnidadeNegocio;
    }

    public void setCodigoUnidadeNegocio(String codigoUnidadeNegocio) {
        this.codigoUnidadeNegocio = codigoUnidadeNegocio;
    }

    public String getGrupoContas() {
        return grupoContas;
    }

    public void setGrupoContas(String grupoContas) {
        this.grupoContas = grupoContas;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getCpfCnpj() {
        return cpfCnpj;
    }

    public void setCpfCnpj(String cpfCnpj) {
        this.cpfCnpj = cpfCnpj;
    }

    public String getNumeroIdFiscal() {
        return numeroIdFiscal;
    }

    public void setNumeroIdFiscal(String numeroIdFiscal) {
        this.numeroIdFiscal = numeroIdFiscal;
    }

    public String getSetorIndustrial() {
        return setorIndustrial;
    }

    public void setSetorIndustrial(String setorIndustrial) {
        this.setorIndustrial = setorIndustrial;
    }

    public String getEmpresaResponsavel() {
        return empresaResponsavel;
    }

    public void setEmpresaResponsavel(String empresaResponsavel) {
        this.empresaResponsavel = empresaResponsavel;
    }

    public String getInscricaoMunicipal() {
        return inscricaoMunicipal;
    }

    public void setInscricaoMunicipal(String inscricaoMunicipal) {
        this.inscricaoMunicipal = inscricaoMunicipal;
    }

    public String getEnderecoFiscal() {
        return enderecoFiscal;
    }

    public void setEnderecoFiscal(String enderecoFiscal) {
        this.enderecoFiscal = enderecoFiscal;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }
}