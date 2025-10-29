package com.seguradora.auditoria.controller;

import com.seguradora.auditoria.dto.sinistro.AnaliseRequest;
import com.seguradora.auditoria.dto.sinistro.SinistroRequest;
import com.seguradora.auditoria.dto.sinistro.SinistroResponse;
import com.seguradora.auditoria.entity.enums.StatusSinistro;
import com.seguradora.auditoria.service.SinistroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sinistros")
@Tag(name = "Sinistros", description = "Endpoints para gerenciamento de sinistros")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class SinistroController {

    @Autowired
    private SinistroService sinistroService;

    @Operation(summary = "Listar todos os sinistros", description = "Retorna lista de todos os sinistros")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de sinistros retornada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping
    public ResponseEntity<List<SinistroResponse>> findAll() {
        List<SinistroResponse> sinistros = sinistroService.findAll();
        return ResponseEntity.ok(sinistros);
    }

    @Operation(summary = "Buscar sinistro por ID", description = "Retorna um sinistro específico por ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Sinistro encontrado"),
        @ApiResponse(responseCode = "404", description = "Sinistro não encontrado"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<SinistroResponse> findById(
            @Parameter(description = "ID do sinistro") @PathVariable Long id) {
        SinistroResponse sinistro = sinistroService.findById(id);
        return ResponseEntity.ok(sinistro);
    }

    @Operation(summary = "Buscar sinistro por número", description = "Retorna um sinistro específico por número")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Sinistro encontrado"),
        @ApiResponse(responseCode = "404", description = "Sinistro não encontrado"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping("/numero/{numero}")
    public ResponseEntity<SinistroResponse> findByNumero(
            @Parameter(description = "Número do sinistro") @PathVariable String numero) {
        SinistroResponse sinistro = sinistroService.findByNumero(numero);
        return ResponseEntity.ok(sinistro);
    }

    @Operation(summary = "Listar sinistros por status", description = "Retorna sinistros filtrados por status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de sinistros por status retornada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<List<SinistroResponse>> findByStatus(
            @Parameter(description = "Status do sinistro") @PathVariable StatusSinistro status) {
        List<SinistroResponse> sinistros = sinistroService.findByStatus(status);
        return ResponseEntity.ok(sinistros);
    }

    @Operation(summary = "Listar sinistros pendentes", description = "Retorna sinistros pendentes ordenados por prioridade")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de sinistros pendentes retornada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping("/pendentes")
    public ResponseEntity<List<SinistroResponse>> findPendentes() {
        List<SinistroResponse> sinistros = sinistroService.findPendentes();
        return ResponseEntity.ok(sinistros);
    }

    @Operation(summary = "Buscar sinistros por termo", description = "Busca sinistros por número, local ou descrição")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Resultados da busca retornados com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping("/buscar")
    public ResponseEntity<List<SinistroResponse>> buscarPorTermo(
            @Parameter(description = "Termo de busca") @RequestParam String termo) {
        List<SinistroResponse> sinistros = sinistroService.buscarPorTermo(termo);
        return ResponseEntity.ok(sinistros);
    }

    @Operation(summary = "Registrar novo sinistro", description = "Registra um novo sinistro no sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Sinistro registrado com sucesso",
                content = @Content(mediaType = "application/json", 
                schema = @Schema(implementation = SinistroResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "404", description = "Apólice não encontrada"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @PostMapping
    public ResponseEntity<SinistroResponse> create(
            @Valid @RequestBody SinistroRequest request,
            Authentication authentication) {
        SinistroResponse sinistro = sinistroService.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(sinistro);
    }

    @Operation(summary = "Iniciar análise do sinistro", description = "Inicia a análise de um sinistro")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Análise iniciada com sucesso"),
        @ApiResponse(responseCode = "404", description = "Sinistro não encontrado"),
        @ApiResponse(responseCode = "400", description = "Sinistro não pode ser analisado"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @PatchMapping("/{id}/iniciar-analise")
    public ResponseEntity<SinistroResponse> iniciarAnalise(
            @Parameter(description = "ID do sinistro") @PathVariable Long id,
            Authentication authentication) {
        SinistroResponse sinistro = sinistroService.iniciarAnalise(id, authentication.getName());
        return ResponseEntity.ok(sinistro);
    }

    @Operation(summary = "Analisar sinistro", description = "Aprova ou reprova um sinistro")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Análise realizada com sucesso"),
        @ApiResponse(responseCode = "404", description = "Sinistro não encontrado"),
        @ApiResponse(responseCode = "400", description = "Dados de análise inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @PatchMapping("/{id}/analisar")
    public ResponseEntity<SinistroResponse> analisar(
            @Parameter(description = "ID do sinistro") @PathVariable Long id,
            @Valid @RequestBody AnaliseRequest request,
            Authentication authentication) {
        SinistroResponse sinistro = sinistroService.analisar(id, request, authentication.getName());
        return ResponseEntity.ok(sinistro);
    }

    @Operation(summary = "Adicionar comentário", description = "Adiciona um comentário ao histórico do sinistro")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Comentário adicionado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Sinistro não encontrado"),
        @ApiResponse(responseCode = "400", description = "Comentário inválido"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @PatchMapping("/{id}/comentario")
    public ResponseEntity<SinistroResponse> adicionarComentario(
            @Parameter(description = "ID do sinistro") @PathVariable Long id,
            @RequestBody String comentario,
            Authentication authentication) {
        SinistroResponse sinistro = sinistroService.adicionarComentario(id, comentario, authentication.getName());
        return ResponseEntity.ok(sinistro);
    }

    @Operation(summary = "Excluir sinistro", description = "Exclui um sinistro (apenas se não finalizado) (apenas ADMIN)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Sinistro excluído com sucesso"),
        @ApiResponse(responseCode = "404", description = "Sinistro não encontrado"),
        @ApiResponse(responseCode = "400", description = "Sinistro não pode ser excluído"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID do sinistro") @PathVariable Long id) {
        sinistroService.delete(id);
        return ResponseEntity.noContent().build();
    }
}