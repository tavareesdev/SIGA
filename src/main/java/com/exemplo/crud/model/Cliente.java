package com.exemplo.crud.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Operação é obrigatória")
    @Column(length = 20, nullable = false)
    private String operacao;

    @NotBlank(message = "Código da Unidade de Negócio é obrigatório")
    @Column(name = "codigo_unidade_negocio", length = 50, nullable = false)
    private String codigoUnidadeNegocio;

    @NotBlank(message = "Grupo de Contas é obrigatório")
    @Column(name = "grupo_contas", length = 50, nullable = false)
    private String grupoContas;

    @NotBlank(message = "Nome do Cliente é obrigatório")
    @Column(name = "nome_cliente", length = 200, nullable = false)
    private String nomeCliente;

    @NotBlank(message = "CPF/CNPJ é obrigatório")
    @Column(name = "cpf_cnpj", length = 18, unique = true, nullable = false)
    private String cpfCnpj;

    @Column(name = "numero_id_fiscal", length = 50)
    private String numeroIdFiscal;

    @Column(name = "setor_industrial", length = 100)
    private String setorIndustrial;

    @NotBlank(message = "Empresa Responsável é obrigatória")
    @Column(name = "empresa_responsavel", length = 200, nullable = false)
    private String empresaResponsavel;

    @Column(name = "inscricao_municipal", length = 50)
    private String inscricaoMunicipal;

    @NotBlank(message = "Endereço Fiscal é obrigatório")
    @Column(name = "endereco_fiscal", length = 200, nullable = false)
    private String enderecoFiscal;

    @Column(length = 20)
    private String numero;

    @Column(length = 100)
    private String complemento;

    @NotBlank(message = "Bairro é obrigatório")
    @Column(length = 100, nullable = false)
    private String bairro;

    @NotBlank(message = "CEP é obrigatório")
    @Column(length = 10, nullable = false)
    private String cep;

    @NotBlank(message = "Cidade é obrigatória")
    @Column(length = 100, nullable = false)
    private String cidade;

    @NotBlank(message = "Estado é obrigatório")
    @Column(length = 2, nullable = false)
    private String estado;

    @NotBlank(message = "País é obrigatório")
    @Column(length = 100, nullable = false)
    private String pais;

    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro;

    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    @Column(nullable = false)
    private Boolean ativo = true;

    // Construtores
    public Cliente() {
        this.dataCadastro = LocalDateTime.now();
        this.dataAtualizacao = LocalDateTime.now();
    }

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

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}