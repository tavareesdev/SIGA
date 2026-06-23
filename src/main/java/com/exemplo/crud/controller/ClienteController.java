package com.exemplo.crud.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.exemplo.crud.dto.ClienteDTO;
import com.exemplo.crud.model.Cliente;
import com.exemplo.crud.service.ClienteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    public String listarClientes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("nomeCliente").ascending());
        Page<Cliente> clientesPage;

        if (search != null && !search.isEmpty()) {
            clientesPage = clienteService.buscarPorTermo(search, pageable);
            model.addAttribute("search", search);
        } else {
            clientesPage = clienteService.listarTodos(pageable);
        }

        model.addAttribute("clientesPage", clientesPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", clientesPage.getTotalPages());
        model.addAttribute("totalItems", clientesPage.getTotalElements());
        model.addAttribute("size", size);

        return "cliente/lista";
    }

    @GetMapping("/novo")
    public String novoCliente(Model model) {
        model.addAttribute("clienteDTO", new ClienteDTO());
        model.addAttribute("acao", "Novo Cliente");
        carregarListasAuxiliares(model);
        return "cliente/formulario";
    }

    @PostMapping("/salvar")
    public String salvarCliente(@Valid @ModelAttribute("clienteDTO") ClienteDTO clienteDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (clienteDTO.getId() == null && clienteService.cpfCnpjJaExiste(clienteDTO.getCpfCnpj())) {
            result.rejectValue("cpfCnpj", "error.cpfCnpj", "CPF/CNPJ já cadastrado");
        }

        if (result.hasErrors()) {
            model.addAttribute("acao", clienteDTO.getId() == null ? "Novo Cliente" : "Editar Cliente");
            carregarListasAuxiliares(model);
            return "cliente/formulario";
        }

        try {
            if (clienteDTO.getId() == null) {
                clienteService.salvar(clienteDTO);
                redirectAttributes.addFlashAttribute("success", "Cliente cadastrado com sucesso!");
            } else {
                clienteService.atualizar(clienteDTO.getId(), clienteDTO);
                redirectAttributes.addFlashAttribute("success", "Cliente atualizado com sucesso!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao salvar cliente: " + e.getMessage());
        }

        return "redirect:/clientes";
    }

    @GetMapping("/editar/{id}")
    public String editarCliente(@PathVariable Long id, Model model) {
        Cliente cliente = clienteService.buscarPorId(id);

        ClienteDTO dto = new ClienteDTO();
        dto.setId(cliente.getId());
        dto.setOperacao(cliente.getOperacao());
        dto.setCodigoUnidadeNegocio(cliente.getCodigoUnidadeNegocio());
        dto.setGrupoContas(cliente.getGrupoContas());
        dto.setNomeCliente(cliente.getNomeCliente());
        dto.setCpfCnpj(cliente.getCpfCnpj());
        dto.setNumeroIdFiscal(cliente.getNumeroIdFiscal());
        dto.setSetorIndustrial(cliente.getSetorIndustrial());
        dto.setEmpresaResponsavel(cliente.getEmpresaResponsavel());
        dto.setInscricaoMunicipal(cliente.getInscricaoMunicipal());
        dto.setEnderecoFiscal(cliente.getEnderecoFiscal());
        dto.setNumero(cliente.getNumero());
        dto.setComplemento(cliente.getComplemento());
        dto.setBairro(cliente.getBairro());
        dto.setCep(cliente.getCep());
        dto.setCidade(cliente.getCidade());
        dto.setEstado(cliente.getEstado());
        dto.setPais(cliente.getPais());
        dto.setAtivo(cliente.getAtivo());

        model.addAttribute("clienteDTO", dto);
        model.addAttribute("acao", "Editar Cliente");
        carregarListasAuxiliares(model);

        return "cliente/formulario";
    }

    @GetMapping("/deletar/{id}")
    public String deletarCliente(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clienteService.deletar(id);
            redirectAttributes.addFlashAttribute("success", "Cliente excluído com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao excluir cliente: " + e.getMessage());
        }
        return "redirect:/clientes";
    }

    @GetMapping("/desativar/{id}")
    public String desativarCliente(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clienteService.desativar(id);
            redirectAttributes.addFlashAttribute("success", "Cliente desativado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao desativar cliente: " + e.getMessage());
        }
        return "redirect:/clientes";
    }

    @GetMapping("/visualizar/{id}")
    public String visualizarCliente(@PathVariable Long id, Model model) {
        Cliente cliente = clienteService.buscarPorId(id);
        model.addAttribute("cliente", cliente);
        return "cliente/visualizar";
    }

    private void carregarListasAuxiliares(Model model) {
        // Operações
        model.addAttribute("operacoes", new String[] { "INCLUSAO", "ALTERACAO", "EXCLUSAO", "CONSULTA" });

        // Unidades de Negócio
        model.addAttribute("unidadesNegocio", new String[] { "001 - Matriz", "002 - Filial SP", "003 - Filial RJ",
                "004 - Filial MG", "005 - Filial RS" });

        // Grupos de Contas
        model.addAttribute("gruposContas",
                new String[] { "PESSOA_FISICA", "PESSOA_JURIDICA", "MEI", "EIRELI", "LTDA", "SA" });

        // Setores Industriais
        model.addAttribute("setoresIndustriais", new String[] {
                "TECNOLOGIA", "INDUSTRIA", "COMERCIO", "SERVICOS", "AGRONEGOCIO",
                "SAUDE", "EDUCACAO", "FINANCAS", "CONSTRUCAO", "TRANSPORTE", "OUTROS"
        });

        // Estados
        model.addAttribute("estados", new String[] {
                "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA",
                "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN",
                "RS", "RO", "RR", "SC", "SP", "SE", "TO"
        });

        // Países
        model.addAttribute("paises", new String[] { "BRASIL", "ARGENTINA", "URUGUAI", "PARAGUAI", "CHILE", "EUA",
                "CANADA", "PORTUGAL", "ESPANHA", "ALEMANHA", "FRANCA", "ITALIA", "INGLATERRA" });
    }
}