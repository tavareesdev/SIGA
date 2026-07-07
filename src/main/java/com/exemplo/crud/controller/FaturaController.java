package com.exemplo.crud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.exemplo.crud.dto.FaturaDTO;
import com.exemplo.crud.model.Cliente;
import com.exemplo.crud.model.Fatura;
import com.exemplo.crud.repository.ClienteRepository;
import com.exemplo.crud.service.FaturaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/faturas")
public class FaturaController {

    private FaturaService faturaService;
    
    @Autowired
    private ClienteRepository clienteRepository;

    @GetMapping
    public String listarFaturas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("dataProcessamento").descending());
        Page<Fatura> faturasPage;

        if (search != null && !search.isEmpty()) {
            faturasPage = faturaService.buscarPorTermo(search, pageable);
            model.addAttribute("search", search);
        } else if (status != null && !status.isEmpty()) {
            faturasPage = faturaService.buscarPorStatus(status, pageable);
            model.addAttribute("statusFilter", status);
        } else {
            faturasPage = faturaService.listarTodos(pageable);
        }

        // Estatísticas
        long totalPendentes = faturaService.contarPorStatus("PENDENTE");
        long totalPagas = faturaService.contarPorStatus("PAGA");
        long totalCanceladas = faturaService.contarPorStatus("CANCELADA");

        model.addAttribute("faturasPage", faturasPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", faturasPage.getTotalPages());
        model.addAttribute("totalItems", faturasPage.getTotalElements());
        model.addAttribute("size", size);
        model.addAttribute("totalPendentes", totalPendentes);
        model.addAttribute("totalPagas", totalPagas);
        model.addAttribute("totalCanceladas", totalCanceladas);

        return "fatura/lista";
    }

    @GetMapping("/nova")
    public String novaFatura(Model model) {
        model.addAttribute("faturaDTO", new FaturaDTO());
        model.addAttribute("acao", "Nova Fatura");
        carregarListasAuxiliares(model);
        return "fatura/formulario";
    }

    @PostMapping("/salvar")
    public String salvarFatura(@Valid @ModelAttribute("faturaDTO") FaturaDTO faturaDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (faturaDTO.getId() == null && faturaService.numeroFaturaJaExiste(faturaDTO.getNumeroFatura())) {
            result.rejectValue("numeroFatura", "error.numeroFatura", "Número da fatura já cadastrado");
        }

        if (result.hasErrors()) {
            model.addAttribute("acao", faturaDTO.getId() == null ? "Nova Fatura" : "Editar Fatura");
            carregarListasAuxiliares(model);
            return "fatura/formulario";
        }

        try {
            if (faturaDTO.getId() == null) {
                faturaService.salvar(faturaDTO);
                redirectAttributes.addFlashAttribute("success", "Fatura cadastrada com sucesso!");
            } else {
                faturaService.atualizar(faturaDTO.getId(), faturaDTO);
                redirectAttributes.addFlashAttribute("success", "Fatura atualizada com sucesso!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao salvar fatura: " + e.getMessage());
        }

        return "redirect:/faturas";
    }

    @GetMapping("/editar/{id}")
    public String editarFatura(@PathVariable Long id, Model model) {
        Fatura fatura = faturaService.buscarPorId(id);

        FaturaDTO dto = new FaturaDTO();
        dto.setId(fatura.getId());
        dto.setNumeroFatura(fatura.getNumeroFatura());
        dto.setDataProcessamento(fatura.getDataProcessamento());
        dto.setNumeroBoleto(fatura.getNumeroBoleto());
        dto.setClienteId(fatura.getCliente().getId());
        dto.setClienteNome(fatura.getCliente().getNomeCliente());
        dto.setValor(fatura.getValor());
        dto.setDataVencimento(fatura.getDataVencimento());
        dto.setStatus(fatura.getStatus());
        dto.setDescricao(fatura.getDescricao());

        model.addAttribute("faturaDTO", dto);
        model.addAttribute("acao", "Editar Fatura");
        carregarListasAuxiliares(model);

        return "fatura/formulario";
    }

    @GetMapping("/deletar/{id}")
    public String deletarFatura(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            faturaService.deletar(id);
            redirectAttributes.addFlashAttribute("success", "Fatura excluída com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao excluir fatura: " + e.getMessage());
        }
        return "redirect:/faturas";
    }

    @GetMapping("/status/{id}/{status}")
    public String alterarStatus(@PathVariable Long id, @PathVariable String status,
            RedirectAttributes redirectAttributes) {
        try {
            faturaService.atualizarStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "Status da fatura alterado para: " + status);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao alterar status: " + e.getMessage());
        }
        return "redirect:/faturas";
    }

    @GetMapping("/visualizar/{id}")
    public String visualizarFatura(@PathVariable Long id, Model model) {
        Fatura fatura = faturaService.buscarPorId(id);
        model.addAttribute("fatura", fatura);
        return "fatura/visualizar";
    }

    private void carregarListasAuxiliares(Model model) {
        List<Cliente> clientes = clienteRepository.findByAtivoTrue(PageRequest.of(0, 100)).getContent();
        model.addAttribute("clientes", clientes);
        model.addAttribute("statusList", new String[] { "PENDENTE", "PAGA", "CANCELADA", "VENCIDA" });
    }
}