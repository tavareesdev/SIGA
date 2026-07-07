package com.exemplo.crud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.exemplo.crud.dto.UsuarioDTO;
import com.exemplo.crud.model.Perfil;
import com.exemplo.crud.model.Usuario;
import com.exemplo.crud.repository.PerfilRepository;
import com.exemplo.crud.service.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class UsuarioController {

    private UsuarioService usuarioService;

    @Autowired
    private PerfilRepository perfilRepository;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("titulo", "Sistema de Cadastro de Usuários");
        return "index";
    }

    @GetMapping("/usuarios")
    public String listarUsuarios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("nome").ascending());
        Page<Usuario> usuariosPage;

        if (search != null && !search.isEmpty()) {
            usuariosPage = usuarioService.buscarPorTermo(search, pageable);
            model.addAttribute("search", search);
        } else {
            usuariosPage = usuarioService.listarTodos(pageable);
        }

        model.addAttribute("usuariosPage", usuariosPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", usuariosPage.getTotalPages());
        model.addAttribute("totalItems", usuariosPage.getTotalElements());
        model.addAttribute("size", size);

        return "usuario/lista"; // Alterado para o caminho com diretório
    }

    @GetMapping("/usuarios/novo")
    public String novoUsuario(Model model) {
        model.addAttribute("usuarioDTO", new UsuarioDTO());
        model.addAttribute("perfis", perfilRepository.findAll());
        model.addAttribute("acao", "Novo Usuário");
        return "usuario/formulario"; // Alterado para o caminho com diretório
    }

    @PostMapping("/usuarios/salvar")
    public String salvarUsuario(@Valid @ModelAttribute("usuarioDTO") UsuarioDTO usuarioDTO,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (usuarioDTO.getId() == null && usuarioService.emailJaExiste(usuarioDTO.getEmail())) {
            result.rejectValue("email", "error.email", "Email já cadastrado");
        }

        if (result.hasErrors()) {
            model.addAttribute("perfis", perfilRepository.findAll());
            model.addAttribute("acao", usuarioDTO.getId() == null ? "Novo Usuário" : "Editar Usuário");
            return "formulario-usuario";
        }

        try {
            if (usuarioDTO.getId() == null) {
                usuarioService.salvar(usuarioDTO);
                redirectAttributes.addFlashAttribute("success", "Usuário cadastrado com sucesso!");
            } else {
                usuarioService.atualizar(usuarioDTO.getId(), usuarioDTO);
                redirectAttributes.addFlashAttribute("success", "Usuário atualizado com sucesso!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao salvar usuário: " + e.getMessage());
        }

        return "redirect:/usuarios";
    }

    @GetMapping("/usuarios/editar/{id}")
    public String editarUsuario(@PathVariable Long id, Model model) {
        Usuario usuario = usuarioService.buscarPorId(id);

        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setEmail(usuario.getEmail());
        dto.setCpf(usuario.getCpf());
        dto.setIdade(usuario.getIdade());
        dto.setAtivo(usuario.getAtivo());
        dto.setPerfisIds(usuario.getPerfis().stream()
                .map(Perfil::getId)
                .collect(java.util.stream.Collectors.toSet()));

        model.addAttribute("usuarioDTO", dto);
        model.addAttribute("perfis", perfilRepository.findAll());
        model.addAttribute("acao", "Editar Usuário");

        return "usuario/formulario"; // Alterado para o caminho com diretório
    }

    @GetMapping("/usuarios/deletar/{id}")
    public String deletarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.deletar(id);
            redirectAttributes.addFlashAttribute("success", "Usuário excluído com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao excluir usuário: " + e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @GetMapping("/usuarios/desativar/{id}")
    public String desativarUsuario(@PathVariable @NonNull Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.desativar(id);
            redirectAttributes.addFlashAttribute("success", "Usuário desativado com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erro ao desativar usuário: " + e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @GetMapping("/perfis")
    public String listarPerfis(Model model) {
        List<Perfil> perfis = perfilRepository.findAll();
        model.addAttribute("perfis", perfis);
        return "perfil/lista"; // Alterado para o caminho com diretório
    }
}