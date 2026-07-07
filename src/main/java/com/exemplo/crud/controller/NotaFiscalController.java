package com.exemplo.crud.controller;

import java.math.BigDecimal;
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

import com.exemplo.crud.dto.NotaFiscalDTO;
import com.exemplo.crud.model.Cliente;
import com.exemplo.crud.model.Fatura;
import com.exemplo.crud.model.NotaFiscal;
import com.exemplo.crud.repository.ClienteRepository;
import com.exemplo.crud.repository.FaturaRepository;
import com.exemplo.crud.service.NotaFiscalService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/notas-fiscais")
@RequiredArgsConstructor
public class NotaFiscalController {

    private NotaFiscalService notaFiscalService;

    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private FaturaRepository faturaRepository;

    @GetMapping
    public String listarNotasFiscais(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("dataProcessamento").descending());
        Page<NotaFiscal> notasPage;

        if (search != null && !search.isEmpty()) {
            notasPage = notaFiscalService.buscarPorTermo(search, pageable);
            model.addAttribute("search", search);
        } else if (status != null && !status.isEmpty()) {
            notasPage = notaFiscalService.buscarPorStatus(status, pageable);
            model.addAttribute("statusFilter", status);
        } else {
            notasPage = notaFiscalService.listarTodos(pageable);
        }

        // Estatísticas
        BigDecimal totalEmitidas = BigDecimal.ZERO;
        List<NotaFiscal> todasNotas = notaFiscalService.listarTodos(PageRequest.of(0, 1000)).getContent();
        totalEmitidas = todasNotas.stream()
                .filter(n -> "EMITIDA".equals(n.getStatus()))
                .map(NotaFiscal::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long quantidadeEmitidas = todasNotas.stream().filter(n -> "EMITIDA".equals(n.getStatus())).count();
        long quantidadeCanceladas = todasNotas.stream().filter(n -> "CANCELADA".equals(n.getStatus())).count();

        model.addAttribute("notasPage", notasPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", notasPage.getTotalPages());
        model.addAttribute("totalItems", notasPage.getTotalElements());
        model.addAttribute("size", size);
        model.addAttribute("totalEmitidas", totalEmitidas);
        model.addAttribute("quantidadeEmitidas", quantidadeEmitidas);
        model.addAttribute("quantidadeCanceladas", quantidadeCanceladas);

        return "notafiscal/lista";
    }

    @GetMapping("/nova")
    public String novaNotaFiscal(Model model) {
        model.addAttribute("notaFiscalDTO", new NotaFiscalDTO());
        model.addAttribute("acao", "Nova Nota Fiscal");
        carregarListasAuxiliares(model);
        return "notafiscal/formulario";
    }

    @PostMapping("/salvar")
    public String salvarNotaFiscal(@Valid @ModelAttribute("notaFiscalDTO") NotaFiscalDTO notaFiscalDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (notaFiscalDTO.getId() == null && notaFiscalService.numeroJaExiste(notaFiscalDTO.getNumero())) {
            result.rejectValue("numero", "error.numero", "Número da nota fiscal já cadastrado");
        }

        if (result.hasErrors()) {
            model.addAttribute("acao", notaFiscalDTO.getId() == null ? "Nova Nota Fiscal" : "Editar Nota Fiscal");
            carregarListasAuxiliares(model);
            return "notafiscal/formulario";
        }

        try {
            if (notaFiscalDTO.getId() == null) {
                notaFiscalService.salvar(notaFiscalDTO);
                redirectAttributes.addFlashAttribute("success", "Nota fiscal cadastrada com sucesso!");
            } else {
                notaFiscalService.atualizar(notaFiscalDTO.getId(), notaFiscalDTO);
                redirectAttributes.addFlashAttribute("success", "Nota fiscal atualizada com sucesso!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao salvar nota fiscal: " + e.getMessage());
        }

        return "redirect:/notas-fiscais";
    }

    @GetMapping("/editar/{id}")
    public String editarNotaFiscal(@PathVariable Long id, Model model) {
        NotaFiscal notaFiscal = notaFiscalService.buscarPorId(id);

        NotaFiscalDTO dto = new NotaFiscalDTO();
        dto.setId(notaFiscal.getId());
        dto.setNumero(notaFiscal.getNumero());
        dto.setDataProcessamento(notaFiscal.getDataProcessamento());
        dto.setValor(notaFiscal.getValor());
        dto.setClienteId(notaFiscal.getCliente().getId());
        dto.setClienteNome(notaFiscal.getCliente().getNomeCliente());
        if (notaFiscal.getFatura() != null) {
            dto.setFaturaId(notaFiscal.getFatura().getId());
            dto.setFaturaNumero(notaFiscal.getFatura().getNumeroFatura());
        }
        dto.setNumeroSerie(notaFiscal.getNumeroSerie());
        dto.setChaveAcesso(notaFiscal.getChaveAcesso());
        dto.setDataEmissao(notaFiscal.getDataEmissao());
        dto.setNaturezaOperacao(notaFiscal.getNaturezaOperacao());
        dto.setTipo(notaFiscal.getTipo());
        dto.setStatus(notaFiscal.getStatus());
        dto.setDescricao(notaFiscal.getDescricao());

        model.addAttribute("notaFiscalDTO", dto);
        model.addAttribute("acao", "Editar Nota Fiscal");
        carregarListasAuxiliares(model);

        return "notafiscal/formulario";
    }

    @GetMapping("/deletar/{id}")
    public String deletarNotaFiscal(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            notaFiscalService.deletar(id);
            redirectAttributes.addFlashAttribute("success", "Nota fiscal excluída com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao excluir nota fiscal: " + e.getMessage());
        }
        return "redirect:/notas-fiscais";
    }

    @GetMapping("/cancelar/{id}")
    public String cancelarNotaFiscal(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            notaFiscalService.cancelar(id);
            redirectAttributes.addFlashAttribute("success", "Nota fiscal cancelada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao cancelar nota fiscal: " + e.getMessage());
        }
        return "redirect:/notas-fiscais";
    }

    @GetMapping("/visualizar/{id}")
    public String visualizarNotaFiscal(@PathVariable Long id, Model model) {
        NotaFiscal notaFiscal = notaFiscalService.buscarPorId(id);
        model.addAttribute("notaFiscal", notaFiscal);
        return "notafiscal/visualizar";
    }

    private void carregarListasAuxiliares(Model model) {
        List<Cliente> clientes = clienteRepository.findByAtivoTrue(PageRequest.of(0, 100)).getContent();
        List<Fatura> faturas = faturaRepository
                .findAll(PageRequest.of(0, 100, Sort.by("dataProcessamento").descending())).getContent();

        model.addAttribute("clientes", clientes);
        model.addAttribute("faturas", faturas);
        model.addAttribute("tipos", new String[] { "SAIDA", "ENTRADA" });
        model.addAttribute("statusList", new String[] { "EMITIDA", "CANCELADA", "AUTORIZADA", "DENEGADA" });
        model.addAttribute("naturezasOperacao", new String[] {
                "VENDA", "DEVOLUCAO", "TRANSFERENCIA", "REMESSA", "BONIFICACAO"
        });
    }
}