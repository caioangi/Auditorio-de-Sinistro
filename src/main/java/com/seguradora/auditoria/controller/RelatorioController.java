package com.seguradora.auditoria.controller;

import com.seguradora.auditoria.service.DashboardService;
import com.seguradora.auditoria.service.report.ExcelReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/relatorios")
@Tag(name = "Relatórios", description = "Endpoints para geração de relatórios e dashboard")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RelatorioController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private ExcelReportService excelReportService;

    @Operation(summary = "Obter dados do dashboard", description = "Retorna métricas e indicadores para o dashboard (apenas ADMIN)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Dados do dashboard retornados com sucesso"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = dashboardService.getDashboardData();
        return ResponseEntity.ok(dashboard);
    }

    @Operation(summary = "Obter métricas de sinistros", description = "Retorna métricas detalhadas de sinistros")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Métricas de sinistros retornadas com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping("/sinistros/metricas")
    public ResponseEntity<Map<String, Object>> getSinistroMetrics() {
        Map<String, Object> metrics = dashboardService.getSinistroMetrics();
        return ResponseEntity.ok(metrics);
    }

    @Operation(summary = "Obter métricas financeiras", description = "Retorna métricas financeiras do sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Métricas financeiras retornadas com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping("/financeiro/metricas")
    public ResponseEntity<Map<String, Object>> getFinancialMetrics() {
        Map<String, Object> metrics = dashboardService.getFinancialMetrics();
        return ResponseEntity.ok(metrics);
    }

    @Operation(summary = "Gerar relatório de sinistros em Excel", 
               description = "Gera e baixa relatório de sinistros em formato Excel para o período especificado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Relatório gerado com sucesso",
                content = @Content(mediaType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")),
        @ApiResponse(responseCode = "400", description = "Parâmetros de data inválidos"),
        @ApiResponse(responseCode = "500", description = "Erro na geração do relatório"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping("/sinistros/excel")
    public ResponseEntity<byte[]> downloadSinistrosExcel(
            @Parameter(description = "Data de início (formato: yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @Parameter(description = "Data de fim (formato: yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        
        try {
            byte[] excelData = excelReportService.generateSinistrosReport(dataInicio, dataFim);
            
            String filename = String.format("relatorio_sinistros_%s_a_%s.xlsx",
                    dataInicio.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    dataFim.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(excelData.length);
            
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(summary = "Gerar relatório executivo em Excel", 
               description = "Gera e baixa relatório executivo com dashboard em formato Excel")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Relatório executivo gerado com sucesso",
                content = @Content(mediaType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")),
        @ApiResponse(responseCode = "500", description = "Erro na geração do relatório"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @GetMapping("/dashboard/excel")
    public ResponseEntity<byte[]> downloadDashboardExcel() {
        try {
            byte[] excelData = excelReportService.generateDashboardReport();
            
            String filename = String.format("relatorio_executivo_%s.xlsx",
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(excelData.length);
            
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
            
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}