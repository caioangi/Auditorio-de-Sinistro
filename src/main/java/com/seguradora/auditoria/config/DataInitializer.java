package com.seguradora.auditoria.config;

import com.seguradora.auditoria.entity.Apolice;
import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.Usuario;
import com.seguradora.auditoria.entity.enums.*;
import com.seguradora.auditoria.repository.ApoliceRepository;
import com.seguradora.auditoria.repository.SinistroRepository;
import com.seguradora.auditoria.repository.UsuarioRepository;
import com.seguradora.auditoria.rules.RuleEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ApoliceRepository apoliceRepository;

    @Autowired
    private SinistroRepository sinistroRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RuleEngine ruleEngine;

    @Override
    public void run(String... args) throws Exception {
        if (usuarioRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        // Create users
        Usuario admin = new Usuario("Administrador", "admin@seguradora.com", "admin", 
                passwordEncoder.encode("admin123"), PerfilUsuario.ADMIN);
        admin.setCpf("12345678901");
        admin.setTelefone("(11) 99999-9999");
        usuarioRepository.save(admin);

        Usuario analista1 = new Usuario("João Silva", "joao@seguradora.com", "joao.silva", 
                passwordEncoder.encode("123456"), PerfilUsuario.BASIC);
        analista1.setCpf("98765432100");
        analista1.setTelefone("(11) 88888-8888");
        usuarioRepository.save(analista1);

        Usuario analista2 = new Usuario("Maria Santos", "maria@seguradora.com", "maria.santos", 
                passwordEncoder.encode("123456"), PerfilUsuario.BASIC);
        analista2.setCpf("11122233344");
        analista2.setTelefone("(11) 77777-7777");
        usuarioRepository.save(analista2);

        // Create policies
        Apolice apolice1 = new Apolice("AP001234", "Carlos Eduardo Silva", "12345678901",
                LocalDate.now().minusYears(1), LocalDate.now().plusYears(1), StatusApolice.ATIVA,
                TipoPlano.PREMIUM, new BigDecimal("2500.00"), new BigDecimal("100000.00"));
        apolice1.setSeguradoEmail("carlos@email.com");
        apolice1.setSeguradoTelefone("(11) 99999-1111");
        apoliceRepository.save(apolice1);

        Apolice apolice2 = new Apolice("AP001235", "Ana Paula Costa", "98765432100",
                LocalDate.now().minusMonths(6), LocalDate.now().plusMonths(18), StatusApolice.ATIVA,
                TipoPlano.BASICO, new BigDecimal("800.00"), new BigDecimal("25000.00"));
        apolice2.setSeguradoEmail("ana@email.com");
        apolice2.setSeguradoTelefone("(11) 88888-2222");
        apoliceRepository.save(apolice2);

        Apolice apolice3 = new Apolice("AP001236", "Empresa XYZ Ltda", "12345678000199",
                LocalDate.now().minusMonths(3), LocalDate.now().plusMonths(21), StatusApolice.ATIVA,
                TipoPlano.EMPRESARIAL, new BigDecimal("15000.00"), new BigDecimal("500000.00"));
        apolice3.setSeguradoEmail("contato@empresaxyz.com");
        apolice3.setSeguradoTelefone("(11) 3333-4444");
        apoliceRepository.save(apolice3);

        // Create claims
        Sinistro sinistro1 = new Sinistro("SIN000001", apolice1, LocalDate.now().minusDays(10),
                "Rua das Flores, 123 - São Paulo/SP", 
                "Colisão traseira em semáforo. Danos na parte traseira do veículo.",
                new BigDecimal("8500.00"), analista1);
        
        // Apply business rules
        RuleEngine.RuleEngineResult result1 = ruleEngine.evaluate(sinistro1);
        sinistro1.setClassificacaoRisco(result1.getClassificacaoFinal());
        sinistro1.setScoreRisco(result1.getTotalScore());
        sinistro1.setMotivoClassificacao(result1.getMotivoClassificacao());
        sinistroRepository.save(sinistro1);

        Sinistro sinistro2 = new Sinistro("SIN000002", apolice2, LocalDate.now().minusDays(5),
                "Avenida Paulista, 1000 - São Paulo/SP",
                "Furto de veículo em estacionamento de shopping center.",
                new BigDecimal("35000.00"), analista2);
        
        RuleEngine.RuleEngineResult result2 = ruleEngine.evaluate(sinistro2);
        sinistro2.setClassificacaoRisco(result2.getClassificacaoFinal());
        sinistro2.setScoreRisco(result2.getTotalScore());
        sinistro2.setMotivoClassificacao(result2.getMotivoClassificacao());
        sinistroRepository.save(sinistro2);

        Sinistro sinistro3 = new Sinistro("SIN000003", apolice3, LocalDate.now().minusDays(2),
                "Rodovia Anhanguera, Km 45 - Jundiaí/SP",
                "Acidente com múltiplos veículos. Danos extensos na frota da empresa.",
                new BigDecimal("125000.00"), analista1);
        
        RuleEngine.RuleEngineResult result3 = ruleEngine.evaluate(sinistro3);
        sinistro3.setClassificacaoRisco(result3.getClassificacaoFinal());
        sinistro3.setScoreRisco(result3.getTotalScore());
        sinistro3.setMotivoClassificacao(result3.getMotivoClassificacao());
        sinistroRepository.save(sinistro3);

        // Create an approved claim
        Sinistro sinistro4 = new Sinistro("SIN000004", apolice1, LocalDate.now().minusDays(30),
                "Rua Augusta, 500 - São Paulo/SP",
                "Danos por granizo no veículo durante tempestade.",
                new BigDecimal("3200.00"), analista2);
        
        sinistro4.aprovar(new BigDecimal("2800.00"), "Sinistro aprovado após análise da documentação e vistoria.");
        sinistro4.setUsuarioAnalise(admin);
        
        RuleEngine.RuleEngineResult result4 = ruleEngine.evaluate(sinistro4);
        sinistro4.setClassificacaoRisco(result4.getClassificacaoFinal());
        sinistro4.setScoreRisco(result4.getTotalScore());
        sinistro4.setMotivoClassificacao(result4.getMotivoClassificacao());
        sinistroRepository.save(sinistro4);

        System.out.println("=== DADOS DE TESTE INICIALIZADOS ===");
        System.out.println("Usuários criados:");
        System.out.println("- Admin: username=admin, password=admin123");
        System.out.println("- Analista 1: username=joao.silva, password=123456");
        System.out.println("- Analista 2: username=maria.santos, password=123456");
        System.out.println("Apólices criadas: " + apoliceRepository.count());
        System.out.println("Sinistros criados: " + sinistroRepository.count());
        System.out.println("=====================================");
    }
}