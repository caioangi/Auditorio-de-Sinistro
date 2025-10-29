package com.seguradora.auditoria.service;

import com.seguradora.auditoria.dto.sinistro.AnaliseRequest;
import com.seguradora.auditoria.dto.sinistro.SinistroRequest;
import com.seguradora.auditoria.dto.sinistro.SinistroResponse;
import com.seguradora.auditoria.entity.*;
import com.seguradora.auditoria.entity.enums.StatusSinistro;
import com.seguradora.auditoria.exception.BusinessException;
import com.seguradora.auditoria.exception.ResourceNotFoundException;
import com.seguradora.auditoria.repository.ApoliceRepository;
import com.seguradora.auditoria.repository.HistoricoSinistroRepository;
import com.seguradora.auditoria.repository.SinistroRepository;
import com.seguradora.auditoria.rules.RuleEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SinistroService {

    @Autowired
    private SinistroRepository sinistroRepository;

    @Autowired
    private ApoliceRepository apoliceRepository;

    @Autowired
    private HistoricoSinistroRepository historicoRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RuleEngine ruleEngine;

    public List<SinistroResponse> findAll() {
        return sinistroRepository.findAll()
                .stream()
                .map(SinistroResponse::from)
                .collect(Collectors.toList());
    }

    public SinistroResponse findById(Long id) {
        Sinistro sinistro = sinistroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sinistro não encontrado com ID: " + id));
        return SinistroResponse.from(sinistro);
    }

    public SinistroResponse findByNumero(String numero) {
        Sinistro sinistro = sinistroRepository.findByNumero(numero)
                .orElseThrow(() -> new ResourceNotFoundException("Sinistro não encontrado: " + numero));
        return SinistroResponse.from(sinistro);
    }

    public List<SinistroResponse> findByStatus(StatusSinistro status) {
        return sinistroRepository.findByStatus(status)
                .stream()
                .map(SinistroResponse::from)
                .collect(Collectors.toList());
    }

    public List<SinistroResponse> findPendentes() {
        return sinistroRepository.findPendentesOrdenadosPorPrioridade()
                .stream()
                .map(SinistroResponse::from)
                .collect(Collectors.toList());
    }

    public List<SinistroResponse> buscarPorTermo(String termo) {
        return sinistroRepository.buscarPorTermo(termo)
                .stream()
                .map(SinistroResponse::from)
                .collect(Collectors.toList());
    }

    public SinistroResponse create(SinistroRequest request, String usernameRegistro) {
        // Find the policy
        Apolice apolice = apoliceRepository.findByNumero(request.getNumeroApolice())
                .orElseThrow(() -> new ResourceNotFoundException("Apólice não encontrada: " + request.getNumeroApolice()));

        // Get the user who is registering the claim
        Usuario usuarioRegistro = usuarioService.getUsuarioEntityByUsername(usernameRegistro);

        // Generate claim number
        String numeroSinistro = generateSinistroNumber();

        // Create the claim
        Sinistro sinistro = new Sinistro(
                numeroSinistro,
                apolice,
                request.getDataSinistro(),
                request.getLocalSinistro(),
                request.getDescricao(),
                request.getValorEstimado(),
                usuarioRegistro
        );

        sinistro.setDocumentosAnexos(request.getDocumentosAnexos());

        // Apply business rules for automatic classification
        RuleEngine.RuleEngineResult ruleResult = ruleEngine.evaluate(sinistro);
        sinistro.setClassificacaoRisco(ruleResult.getClassificacaoFinal());
        sinistro.setScoreRisco(ruleResult.getTotalScore());
        sinistro.setMotivoClassificacao(ruleResult.getMotivoClassificacao());

        // Save the claim
        sinistro = sinistroRepository.save(sinistro);

        // Create history record
        HistoricoSinistro historico = HistoricoSinistro.criarRegistro(sinistro, usuarioRegistro);
        historicoRepository.save(historico);

        return SinistroResponse.from(sinistro);
    }

    public SinistroResponse iniciarAnalise(Long id, String usernameAnalista) {
        Sinistro sinistro = sinistroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sinistro não encontrado com ID: " + id));

        if (!sinistro.isPodeSerAnalisado()) {
            throw new BusinessException("Sinistro não pode ser analisado no status atual: " + sinistro.getStatus());
        }

        Usuario analista = usuarioService.getUsuarioEntityByUsername(usernameAnalista);
        sinistro.iniciarAnalise(analista);

        sinistro = sinistroRepository.save(sinistro);

        // Create history record
        HistoricoSinistro historico = HistoricoSinistro.criarInicioAnalise(sinistro, analista);
        historicoRepository.save(historico);

        return SinistroResponse.from(sinistro);
    }

    public SinistroResponse analisar(Long id, AnaliseRequest request, String usernameAnalista) {
        Sinistro sinistro = sinistroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sinistro não encontrado com ID: " + id));

        if (!sinistro.isPodeSerAnalisado()) {
            throw new BusinessException("Sinistro não pode ser analisado no status atual: " + sinistro.getStatus());
        }

        Usuario analista = usuarioService.getUsuarioEntityByUsername(usernameAnalista);

        HistoricoSinistro historico;

        if (request.getStatus() == StatusSinistro.APROVADO) {
            if (request.getValorAprovado() == null) {
                throw new BusinessException("Valor aprovado é obrigatório para aprovação");
            }
            sinistro.aprovar(request.getValorAprovado(), request.getObservacoes());
            historico = HistoricoSinistro.criarAprovacao(sinistro, analista, request.getObservacoes());
        } else if (request.getStatus() == StatusSinistro.REPROVADO) {
            sinistro.reprovar(request.getObservacoes());
            historico = HistoricoSinistro.criarReprovacao(sinistro, analista, request.getObservacoes());
        } else {
            throw new BusinessException("Status inválido para análise: " + request.getStatus());
        }

        sinistro.setUsuarioAnalise(analista);
        sinistro = sinistroRepository.save(sinistro);

        // Create history record
        historicoRepository.save(historico);

        return SinistroResponse.from(sinistro);
    }

    public SinistroResponse adicionarComentario(Long id, String comentario, String username) {
        Sinistro sinistro = sinistroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sinistro não encontrado com ID: " + id));

        Usuario usuario = usuarioService.getUsuarioEntityByUsername(username);

        // Create history record for comment
        HistoricoSinistro historico = HistoricoSinistro.criarComentario(sinistro, usuario, comentario);
        historicoRepository.save(historico);

        return SinistroResponse.from(sinistro);
    }

    public void delete(Long id) {
        Sinistro sinistro = sinistroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sinistro não encontrado com ID: " + id));

        if (sinistro.isFinalizado()) {
            throw new BusinessException("Não é possível excluir sinistro finalizado");
        }

        sinistroRepository.delete(sinistro);
    }

    private String generateSinistroNumber() {
        // Simple implementation - in production, this should be more sophisticated
        long count = sinistroRepository.count();
        return String.format("SIN%06d", count + 1);
    }

    // Method to get Sinistro entity (for internal use)
    public Sinistro getSinistroEntity(Long id) {
        return sinistroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sinistro não encontrado com ID: " + id));
    }
}