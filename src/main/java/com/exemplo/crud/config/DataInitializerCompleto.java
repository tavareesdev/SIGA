package com.exemplo.crud.config;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.exemplo.crud.model.Cliente;
import com.exemplo.crud.model.Fatura;
import com.exemplo.crud.model.NotaFiscal;
import com.exemplo.crud.model.Perfil;
import com.exemplo.crud.model.Usuario;
import com.exemplo.crud.repository.ClienteRepository;
import com.exemplo.crud.repository.FaturaRepository;
import com.exemplo.crud.repository.NotaFiscalRepository;
import com.exemplo.crud.repository.PerfilRepository;
import com.exemplo.crud.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializerCompleto implements CommandLineRunner {

    private final PerfilRepository perfilRepository;

    private final UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder;

    private final ClienteRepository clienteRepository;

    private final FaturaRepository faturaRepository;

    private final NotaFiscalRepository notaFiscalRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("=== Iniciando inicialização dos dados ===");

        if (perfilRepository.count() == 0) {
            inicializarPerfis();
        }

        if (usuarioRepository.count() == 0) {
            inicializarUsuarios();
            inicializarUsuariosMassa();
            inicializarClientes();
            inicializarFaturas();
            inicializarNotasFiscais();
        }

        System.out.println("=== Inicialização concluída! ===");
        System.out.println("Total de perfis: " + perfilRepository.count());
        System.out.println("Total de usuários: " + usuarioRepository.count());
    }

    private void inicializarFaturas() {
        System.out.println("Criando faturas de exemplo...");

        List<Cliente> clientes = clienteRepository.findAll();
        if (clientes.isEmpty()) {
            return;
        }

        List<Fatura> faturas = new ArrayList<>();

        // Fatura 1
        Fatura fatura1 = new Fatura();
        fatura1.setNumeroFatura("FAT-2024-0001");
        fatura1.setDataProcessamento(LocalDateTime.now().minusDays(10));
        fatura1.setNumeroBoleto("34191.79001 01011.231009 11010.120005 1 1234567890");
        fatura1.setCliente(clientes.get(0));

        BigDecimal price = new BigDecimal("19.99");
        fatura1.setValor(price);

        fatura1.setDataVencimento(LocalDateTime.now().plusDays(5));
        fatura1.setStatus("PENDENTE");
        fatura1.setDescricao("Serviços de consultoria - Mês de outubro");
        faturas.add(fatura1);

        // Fatura 2
        Fatura fatura2 = new Fatura();
        fatura2.setNumeroFatura("FAT-2024-0002");
        fatura2.setDataProcessamento(LocalDateTime.now().minusDays(5));
        fatura2.setNumeroBoleto("34191.79002 01011.231010 11010.120006 2 1234567891");
        fatura2.setCliente(clientes.get(0));

        BigDecimal price2 = new BigDecimal("3200.50");
        fatura2.setValor(price2);

        fatura2.setDataVencimento(LocalDateTime.now().minusDays(2));
        fatura2.setStatus("PAGA");
        fatura2.setDescricao("Licenciamento de software");
        faturas.add(fatura2);

        // Fatura 3
        Fatura fatura3 = new Fatura();
        fatura3.setNumeroFatura("FAT-2024-0003");
        fatura3.setDataProcessamento(LocalDateTime.now().minusDays(15));
        fatura3.setNumeroBoleto("34191.79003 01011.231011 11010.120007 3 1234567892");
        fatura3.setCliente(clientes.get(0));
        
        BigDecimal price3 = new BigDecimal("890.75");
        fatura3.setValor(price3);

        fatura3.setDataVencimento(LocalDateTime.now().minusDays(7));
        fatura3.setStatus("VENCIDA");
        fatura3.setDescricao("Manutenção preventiva");
        faturas.add(fatura3);
        faturaRepository.saveAll(faturas);
        System.out.println("Faturas criadas: " + faturas.size());
    }

    private void inicializarNotasFiscais() {
        System.out.println("Criando notas fiscais de exemplo...");

        List<Cliente> clientes = clienteRepository.findAll();
        List<Fatura> faturas = faturaRepository.findAll();

        if (clientes.isEmpty()) {
            return;
        }

        List<NotaFiscal> notas = new ArrayList<>();

        // Nota Fiscal 1
        NotaFiscal nota1 = new NotaFiscal();
        nota1.setNumero("NF-2024-000001");
        nota1.setDataProcessamento(LocalDateTime.now().minusDays(5));

        BigDecimal price = new BigDecimal("19.99");
        nota1.setValor(price);
        nota1.setCliente(clientes.get(0));
        nota1.setFatura(faturas.isEmpty() ? null : faturas.get(0));
        nota1.setNumeroSerie("001");
        nota1.setChaveAcesso("35240512345678000135550010000000011000000001");
        nota1.setDataEmissao(LocalDateTime.now().minusDays(5));
        nota1.setNaturezaOperacao("VENDA");
        nota1.setTipo("SAIDA");
        nota1.setStatus("EMITIDA");
        nota1.setDescricao("Venda de produtos de informática");
        notas.add(nota1);

        // // Nota Fiscal 2
        // NotaFiscal nota2 = new NotaFiscal();
        // nota2.setNumero("NF-2024-000002");
        // nota2.setDataProcessamento(LocalDateTime.now().minusDays(3));
        // //nota2.setValor(3200.50);
        // nota2.setCliente(clientes.get(1));
        // nota2.setFatura(faturas.size() > 1 ? faturas.get(1) : null);
        // nota2.setNumeroSerie("002");
        // nota2.setChaveAcesso("35240512345678000135550010000000021000000002");
        // nota2.setDataEmissao(LocalDateTime.now().minusDays(3));
        // nota2.setNaturezaOperacao("SERVICO");
        // nota2.setTipo("SAIDA");
        // nota2.setStatus("AUTORIZADA");
        // nota2.setDescricao("Prestação de serviços de consultoria");
        // notas.add(nota2);

        // // Nota Fiscal 3
        // NotaFiscal nota3 = new NotaFiscal();
        // nota3.setNumero("NF-2024-000003");
        // nota3.setDataProcessamento(LocalDateTime.now().minusDays(1));
        // //nota3.setValor(890.75);
        // nota3.setCliente(clientes.get(2));
        // nota3.setNumeroSerie("003");
        // nota3.setChaveAcesso("35240512345678000135550010000000031000000003");
        // nota3.setDataEmissao(LocalDateTime.now().minusDays(1));
        // nota3.setNaturezaOperacao("VENDA");
        // nota3.setTipo("SAIDA");
        // nota3.setStatus("EMITIDA");
        // nota3.setDescricao("Material de escritório");
        // notas.add(nota3);

        notaFiscalRepository.saveAll(notas);
        System.out.println("Notas fiscais criadas: " + notas.size());
    }

    private void inicializarPerfis() {
        System.out.println("Criando perfis...");

        Perfil admin = new Perfil("ADMIN", "Administrador do sistema - Acesso total");
        Perfil manager = new Perfil("MANAGER", "Gerente - Acesso a relatórios");
        Perfil user = new Perfil("USER", "Usuário comum - Acesso básico");

        perfilRepository.saveAll(List.of(admin, manager, user));
        System.out.println("Perfis criados: ADMIN, MANAGER, USER");
    }

    private void inicializarClientes() {
        System.out.println("Criando clientes de exemplo...");

        Cliente cliente1 = new Cliente();
        cliente1.setOperacao("INCLUSAO");
        cliente1.setCodigoUnidadeNegocio("001 - Matriz");
        cliente1.setGrupoContas("PESSOA_JURIDICA");
        cliente1.setNomeCliente("Empresa ABC Ltda");
        cliente1.setCpfCnpj("12345678000199");
        cliente1.setSetorIndustrial("TECNOLOGIA");
        cliente1.setEmpresaResponsavel("ABC Corporation");
        cliente1.setEnderecoFiscal("Av. Paulista");
        cliente1.setNumero("1000");
        cliente1.setComplemento("Sala 101");
        cliente1.setBairro("Bela Vista");
        cliente1.setCep("01310100");
        cliente1.setCidade("São Paulo");
        cliente1.setEstado("SP");
        cliente1.setPais("BRASIL");
        cliente1.setAtivo(true);

        clienteRepository.saveAll(List.of(cliente1));
    }

    private void inicializarUsuarios() {
        System.out.println("Criando usuários de exemplo...");

        Perfil admin = perfilRepository.findByNome("ADMIN").orElseThrow();
        Perfil manager = perfilRepository.findByNome("MANAGER").orElseThrow();
        Perfil user = perfilRepository.findByNome("USER").orElseThrow();

        // Administrador
        Usuario adminUser = criarUsuario(
                "Administrador Master",
                "admin@sistema.com",
                passwordEncoder.encode("admin123"),
                "11122233344",
                35,
                true,
                Set.of(admin, manager, user));

        // Gerentes
        Usuario gerente1 = criarUsuario(
                "Roberto Gerente Silva",
                "roberto.gerente@empresa.com",
                passwordEncoder.encode("gerente123"),
                "22233344455",
                42,
                true,
                Set.of(manager, user));

        Usuario gerente2 = criarUsuario(
                "Ana Gerente Costa",
                "ana.gerente@empresa.com",
                passwordEncoder.encode("gerente123"),
                "33344455566",
                38,
                true,
                Set.of(manager, user));

        // Usuários comuns
        Usuario usuario1 = criarUsuario(
                "Maria Oliveira",
                "maria.oliveira@email.com",
                passwordEncoder.encode("usuario123"),
                "44455566677",
                28,
                true,
                Set.of(user));

        Usuario usuario2 = criarUsuario(
                "José Santos",
                "jose.santos@email.com",
                passwordEncoder.encode("usuario123"),
                "55566677788",
                32,
                true,
                Set.of(user));

        Usuario usuario3 = criarUsuario(
                "Fernanda Lima",
                "fernanda.lima@email.com",
                passwordEncoder.encode("usuario123"),
                "66677788899",
                26,
                true,
                Set.of(user));

        // Usuário inativo
        Usuario inativo = criarUsuario(
                "Carlos Inativo",
                "carlos.inativo@email.com",
                passwordEncoder.encode("inativo123"),
                "77788899900",
                45,
                false,
                Set.of(user));

        usuarioRepository.saveAll(List.of(adminUser, gerente1, gerente2, usuario1, usuario2, usuario3, inativo));

        System.out.println("Usuários de exemplo criados!");
        exibirCredenciais();
    }

    private void inicializarUsuariosMassa() {
        System.out.println("Criando usuários adicionais para teste de paginação...");

        Perfil user = perfilRepository.findByNome("USER").orElseThrow();
        List<Usuario> usuariosMassa = new ArrayList<>();

        String[] nomes = {
                "Ana Silva", "Bruno Costa", "Carla Santos", "Daniel Oliveira", "Elena Souza",
                "Fernando Lima", "Gabriela Rocha", "Henrique Alves", "Isabela Ferreira", "João Pedro"
        };

        for (int i = 0; i < nomes.length; i++) {
            String nome = nomes[i];
            String email = nome.toLowerCase().replace(" ", ".") + i + "@email.com";
            String cpf = String.format("%011d", 10000000000L + i);
            int idade = 20 + (i % 40);

            Usuario usuario = criarUsuario(
                    nome,
                    email,
                    passwordEncoder.encode("senha123"),
                    cpf,
                    idade,
                    true,
                    Set.of(user));
            usuariosMassa.add(usuario);
        }

        usuarioRepository.saveAll(usuariosMassa);
        System.out.println("Mais " + nomes.length + " usuários criados para teste!");
    }

    private Usuario criarUsuario(String nome, String email, String senhaCriptografada,
            String cpf, Integer idade, Boolean ativo, Set<Perfil> perfis) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha(senhaCriptografada);
        usuario.setCpf(cpf);
        usuario.setIdade(idade);
        usuario.setDataCadastro(LocalDateTime.now());
        usuario.setAtivo(ativo);
        usuario.setPerfis(perfis);
        return usuario;
    }

    private void exibirCredenciais() {
        System.out.println("\n=== CREDENCIAIS DE ACESSO ===");
        System.out.println("Administrador:");
        System.out.println("  Email: admin@sistema.com");
        System.out.println("  Senha: admin123");
        System.out.println("\nGerentes:");
        System.out.println("  Email: roberto.gerente@empresa.com / gerente123");
        System.out.println("  Email: ana.gerente@empresa.com / gerente123");
        System.out.println("\nUsuários comuns:");
        System.out.println("  Email: maria.oliveira@email.com / usuario123");
        System.out.println("  Email: jose.santos@email.com / usuario123");
        System.out.println("  Email: fernanda.lima@email.com / usuario123");
        System.out.println("\nUsuário inativo:");
        System.out.println("  Email: carlos.inativo@email.com / inativo123");
        System.out.println("=============================\n");
    }
}
