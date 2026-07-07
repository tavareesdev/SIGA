package com.exemplo.crud.controller;

import com.exemplo.crud.model.Cliente;
import com.exemplo.crud.model.Fatura;
import com.exemplo.crud.model.NotaFiscal;
import com.exemplo.crud.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/relatorios")
public class RelatorioController {
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private FaturaRepository faturaRepository;
    
    @Autowired
    private NotaFiscalRepository notaFiscalRepository;
    
    @Autowired
    private PerfilRepository perfilRepository;

    @GetMapping
    public String relatorios(Model model) {
        // Totais gerais
        model.addAttribute("totalUsuarios", usuarioRepository.count());
        model.addAttribute("totalClientes", clienteRepository.count());
        model.addAttribute("totalFaturas", faturaRepository.count());
        model.addAttribute("totalNotas", notaFiscalRepository.count());
        model.addAttribute("totalPerfis", perfilRepository.count());

        // Usuários ativos vs inativos
        long usuariosAtivos = usuarioRepository.findByAtivoTrue(PageRequest.of(0, 1)).getTotalElements();
        long usuariosInativos = usuarioRepository.count() - usuariosAtivos;
        model.addAttribute("usuariosAtivos", usuariosAtivos);
        model.addAttribute("usuariosInativos", usuariosInativos);

        // Clientes ativos vs inativos
        long clientesAtivos = clienteRepository.findByAtivoTrue(PageRequest.of(0, 1)).getTotalElements();
        long clientesInativos = clienteRepository.count() - clientesAtivos;
        model.addAttribute("clientesAtivos", clientesAtivos);
        model.addAttribute("clientesInativos", clientesInativos);

        // Status das faturas
        long faturasPendentes = faturaRepository.countByStatus("PENDENTE");
        long faturasPagas = faturaRepository.countByStatus("PAGA");
        long faturasCanceladas = faturaRepository.countByStatus("CANCELADA");
        model.addAttribute("faturasPendentes", faturasPendentes);
        model.addAttribute("faturasPagas", faturasPagas);
        model.addAttribute("faturasCanceladas", faturasCanceladas);

        // Valores totais das faturas
        // List<Fatura> todasFaturas = faturaRepository.findAll();
        // double valorTotalFaturas = todasFaturas.stream().mapToDouble(f ->
        // f.getValor() != null ? f.getValor() : 0)
        // .sum();
        // double valorPendente = todasFaturas.stream().filter(f ->
        // "PENDENTE".equals(f.getStatus()))
        // .mapToDouble(f -> f.getValor() != null ? f.getValor() : 0).sum();
        // double valorPago = todasFaturas.stream().filter(f ->
        // "PAGA".equals(f.getStatus()))
        // .mapToDouble(f -> f.getValor() != null ? f.getValor() : 0).sum();
        // model.addAttribute("valorTotalFaturas", valorTotalFaturas);
        // model.addAttribute("valorPendente", valorPendente);
        // model.addAttribute("valorPago", valorPago);

        // Status das notas fiscais
        List<NotaFiscal> todasNotas = notaFiscalRepository.findAll();
        long notasEmitidas = todasNotas.stream()
                .filter(n -> "EMITIDA".equals(n.getStatus()) || "AUTORIZADA".equals(n.getStatus())).count();
        long notasCanceladas = todasNotas.stream().filter(n -> "CANCELADA".equals(n.getStatus())).count();
        // double valorNotasEmitidas = todasNotas.stream()
        // .filter(n -> "EMITIDA".equals(n.getStatus()) ||
        // "AUTORIZADA".equals(n.getStatus()))
        // .mapToDouble(NotaFiscal::getValor).sum();
        model.addAttribute("notasEmitidas", notasEmitidas);
        model.addAttribute("notasCanceladas", notasCanceladas);
        // model.addAttribute("valorNotasEmitidas", valorNotasEmitidas);

        return "relatorio/dashboard";
    }

    // Gráfico: Usuários por perfil
    @GetMapping("/usuarios-por-perfil")
    @ResponseBody
    public Map<String, Object> usuariosPorPerfil() {
        Map<String, Object> response = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();

        var perfis = perfilRepository.findAll();
        for (var perfil : perfis) {
            long count = usuarioRepository.findAll().stream()
                    .filter(u -> u.getPerfis().contains(perfil))
                    .count();
            if (count > 0) {
                labels.add(perfil.getNome());
                values.add(count);
            }
        }

        response.put("labels", labels);
        response.put("values", values);
        return response;
    }

    // Gráfico: Faturas por mês
    @GetMapping("/faturas-por-mes")
    @ResponseBody
    public Map<String, Object> faturasPorMes() {
        Map<String, Object> response = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<Double> valores = new ArrayList<>();

        LocalDate now = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate mes = now.minusMonths(i);
            String nomeMes = mes.format(DateTimeFormatter.ofPattern("MMM/yy"));
            // double total = faturaRepository.findAll().stream()
            // .filter(f -> f.getDataProcessamento().getYear() == mes.getYear() &&
            // f.getDataProcessamento().getMonthValue() == mes.getMonthValue())
            // .mapToDouble(f -> f.getValor() != null ? f.getValor() : 0)
            // .sum();

            labels.add(nomeMes);
            // valores.add(total);
        }

        response.put("labels", labels);
        response.put("values", valores);
        return response;
    }

    // Gráfico: Top 5 clientes por faturamento
    @GetMapping("/top-clientes")
    @ResponseBody
    public Map<String, Object> topClientes() {
        Map<String, Object> response = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<Double> valores = new ArrayList<>();

        Map<Long, Double> faturamentoPorCliente = new HashMap<>();
        // List<Fatura> faturasPagas = faturaRepository.findAll().stream()
        // .filter(f -> "PAGA".equals(f.getStatus()))
        // .collect(Collectors.toList());

        // for (Fatura fatura : faturasPagas) {
        // Long clienteId = fatura.getCliente().getId();
        // faturamentoPorCliente.merge(clienteId, fatura.getValor(), Double::sum);
        // }

        faturamentoPorCliente.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(5)
                .forEach(entry -> {
                    clienteRepository.findById(entry.getKey()).ifPresent(cliente -> {
                        labels.add(cliente.getNomeCliente().length() > 20
                                ? cliente.getNomeCliente().substring(0, 20) + "..."
                                : cliente.getNomeCliente());
                        valores.add(entry.getValue());
                    });
                });

        response.put("labels", labels);
        response.put("values", valores);
        return response;
    }

    // Gráfico: Distribuição por estado
    @GetMapping("/clientes-por-estado")
    @ResponseBody
    public Map<String, Object> clientesPorEstado() {
        Map<String, Object> response = new HashMap<>();
        Map<String, Long> clientesPorEstado = new HashMap<>();

        List<Cliente> clientes = clienteRepository.findAll();
        for (Cliente cliente : clientes) {
            String estado = cliente.getEstado();
            clientesPorEstado.merge(estado, 1L, Long::sum);
        }

        List<Map<String, Object>> data = new ArrayList<>();
        for (Map.Entry<String, Long> entry : clientesPorEstado.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("estado", entry.getKey());
            item.put("quantidade", entry.getValue());
            data.add(item);
        }

        response.put("data", data);
        return response;
    }

    // Relatório de faturas com filtros
    @GetMapping("/faturas-filtrado")
    public String relatorioFaturas(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) Long clienteId,
            Model model) {

        List<Fatura> faturas = faturaRepository.findAll();

        // Aplicar filtros
        if (status != null && !status.isEmpty()) {
            faturas = faturas.stream().filter(f -> status.equals(f.getStatus())).collect(Collectors.toList());
        }

        // if (dataInicio != null) {
        // faturas = faturas.stream().filter(f ->
        // !f.getDataProcessamento().isBefore(dataInicio))
        // .collect(Collectors.toList());
        // }

        // if (dataFim != null) {
        // faturas = faturas.stream().filter(f ->
        // !f.getDataProcessamento().isAfter(dataFim))
        // .collect(Collectors.toList());
        // }

        if (clienteId != null) {
            faturas = faturas.stream().filter(f -> clienteId.equals(f.getCliente().getId()))
                    .collect(Collectors.toList());
        }

        // Totais do filtro
        // double valorTotal = faturas.stream().mapToDouble(f -> f.getValor() != null ?
        // f.getValor() : 0).sum();
        // double valorPendente = faturas.stream().filter(f ->
        // "PENDENTE".equals(f.getStatus()))
        // .mapToDouble(f -> f.getValor() != null ? f.getValor() : 0).sum();
        // double valorPago = faturas.stream().filter(f -> "PAGA".equals(f.getStatus()))
        // .mapToDouble(f -> f.getValor() != null ? f.getValor() : 0).sum();

        model.addAttribute("faturas", faturas);
        model.addAttribute("statusFilter", status);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("clienteId", clienteId);
        // model.addAttribute("valorTotal", valorTotal);
        // model.addAttribute("valorPendente", valorPendente);
        // model.addAttribute("valorPago", valorPago);
        model.addAttribute("clientes", clienteRepository.findAll());

        return "relatorio/faturas";
    }

    // Relatório de notas fiscais com filtros
    @GetMapping("/notas-filtrado")
    public String relatorioNotas(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) Long clienteId,
            Model model) {

        List<NotaFiscal> notas = notaFiscalRepository.findAll();

        // Aplicar filtros
        if (status != null && !status.isEmpty()) {
            notas = notas.stream().filter(n -> status.equals(n.getStatus())).collect(Collectors.toList());
        }

        // if (dataInicio != null) {
        // notas = notas.stream().filter(n ->
        // !n.getDataProcessamento().isBefore(dataInicio))
        // .collect(Collectors.toList());
        // }

        // if (dataFim != null) {
        // notas = notas.stream().filter(n ->
        // !n.getDataProcessamento().isAfter(dataFim)).collect(Collectors.toList());
        // }

        if (clienteId != null) {
            notas = notas.stream().filter(n -> clienteId.equals(n.getCliente().getId())).collect(Collectors.toList());
        }

        // double valorTotal = notas.stream().mapToDouble(NotaFiscal::getValor).sum();

        model.addAttribute("notas", notas);
        model.addAttribute("statusFilter", status);
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);
        model.addAttribute("clienteId", clienteId);
        // model.addAttribute("valorTotal", valorTotal);
        model.addAttribute("clientes", clienteRepository.findAll());

        return "relatorio/notas";
    }

    // Exportar relatório de faturas para CSV
    @GetMapping("/exportar-faturas")
    @ResponseBody
    public String exportarFaturas(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {

        List<Fatura> faturas = faturaRepository.findAll();

        if (status != null && !status.isEmpty()) {
            faturas = faturas.stream().filter(f -> status.equals(f.getStatus())).collect(Collectors.toList());
        }
        // if (dataInicio != null) {
        // faturas = faturas.stream().filter(f ->
        // !f.getDataProcessamento().isBefore(dataInicio))
        // .collect(Collectors.toList());
        // }
        // if (dataFim != null) {
        // faturas = faturas.stream().filter(f ->
        // !f.getDataProcessamento().isAfter(dataFim))
        // .collect(Collectors.toList());
        // }

        StringBuilder csv = new StringBuilder();
        csv.append("ID;Número da Fatura;Cliente;Valor;Data Processamento;Data Vencimento;Status\n");

        for (Fatura f : faturas) {
            csv.append(f.getId()).append(";")
                    .append(f.getNumeroFatura()).append(";")
                    .append(f.getCliente().getNomeCliente()).append(";")
                    .append(f.getValor()).append(";")
                    .append(f.getDataProcessamento()).append(";")
                    .append(f.getDataVencimento()).append(";")
                    .append(f.getStatus()).append("\n");
        }

        return csv.toString();
    }
}