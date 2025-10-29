package com.seguradora.auditoria.service.report;

import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.repository.SinistroRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcelReportService {

    @Autowired
    private SinistroRepository sinistroRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] generateSinistrosReport(LocalDate dataInicio, LocalDate dataFim) throws IOException {
        List<Sinistro> sinistros = sinistroRepository.findByDataSinistroBetween(dataInicio, dataFim);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Relatório de Sinistros");
            
            // Create header style
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dateStyle = createDateStyle(workbook);
            CellStyle currencyStyle = createCurrencyStyle(workbook);
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "Número", "Apólice", "Segurado", "Data Sinistro", "Data Registro",
                "Local", "Descrição", "Valor Estimado", "Valor Aprovado", "Status",
                "Classificação Risco", "Score Risco", "Usuário Registro", "Usuário Análise"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Fill data rows
            int rowNum = 1;
            for (Sinistro sinistro : sinistros) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(sinistro.getNumero());
                row.createCell(1).setCellValue(sinistro.getApolice().getNumero());
                row.createCell(2).setCellValue(sinistro.getApolice().getSeguradoNome());
                
                Cell dataSinistroCell = row.createCell(3);
                dataSinistroCell.setCellValue(sinistro.getDataSinistro().format(DATE_FORMATTER));
                dataSinistroCell.setCellStyle(dateStyle);
                
                Cell dataRegistroCell = row.createCell(4);
                dataRegistroCell.setCellValue(sinistro.getDataRegistro().format(DATETIME_FORMATTER));
                dataRegistroCell.setCellStyle(dateStyle);
                
                row.createCell(5).setCellValue(sinistro.getLocalSinistro());
                row.createCell(6).setCellValue(sinistro.getDescricao());
                
                Cell valorEstimadoCell = row.createCell(7);
                valorEstimadoCell.setCellValue(sinistro.getValorEstimado().doubleValue());
                valorEstimadoCell.setCellStyle(currencyStyle);
                
                Cell valorAprovadoCell = row.createCell(8);
                if (sinistro.getValorAprovado() != null) {
                    valorAprovadoCell.setCellValue(sinistro.getValorAprovado().doubleValue());
                } else {
                    valorAprovadoCell.setCellValue("-");
                }
                valorAprovadoCell.setCellStyle(currencyStyle);
                
                row.createCell(9).setCellValue(sinistro.getStatus().getDescricao());
                row.createCell(10).setCellValue(sinistro.getClassificacaoRisco() != null ? 
                    sinistro.getClassificacaoRisco().getDescricao() : "-");
                row.createCell(11).setCellValue(sinistro.getScoreRisco() != null ? 
                    sinistro.getScoreRisco() : 0);
                row.createCell(12).setCellValue(sinistro.getUsuarioRegistro() != null ? 
                    sinistro.getUsuarioRegistro().getNome() : "-");
                row.createCell(13).setCellValue(sinistro.getUsuarioAnalise() != null ? 
                    sinistro.getUsuarioAnalise().getNome() : "-");
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // Write to byte array
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    public byte[] generateDashboardReport() throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            // Summary sheet
            Sheet summarySheet = workbook.createSheet("Resumo Executivo");
            createSummarySheet(summarySheet, workbook);
            
            // Sinistros by status sheet
            Sheet statusSheet = workbook.createSheet("Sinistros por Status");
            createStatusSheet(statusSheet, workbook);
            
            // Risk classification sheet
            Sheet riskSheet = workbook.createSheet("Classificação de Risco");
            createRiskSheet(riskSheet, workbook);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private void createSummarySheet(Sheet sheet, Workbook workbook) {
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);
        
        int rowNum = 0;
        
        // Title
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("RELATÓRIO EXECUTIVO - SISTEMA DE AUDITORIA DE SINISTROS");
        titleCell.setCellStyle(headerStyle);
        
        rowNum++; // Empty row
        
        // Summary data
        String[][] summaryData = {
            {"Total de Sinistros", String.valueOf(sinistroRepository.count())},
            {"Sinistros Registrados", String.valueOf(sinistroRepository.countByStatus(com.seguradora.auditoria.entity.enums.StatusSinistro.REGISTRADO))},
            {"Sinistros em Análise", String.valueOf(sinistroRepository.countByStatus(com.seguradora.auditoria.entity.enums.StatusSinistro.EM_ANALISE))},
            {"Sinistros Aprovados", String.valueOf(sinistroRepository.countByStatus(com.seguradora.auditoria.entity.enums.StatusSinistro.APROVADO))},
            {"Sinistros Reprovados", String.valueOf(sinistroRepository.countByStatus(com.seguradora.auditoria.entity.enums.StatusSinistro.REPROVADO))}
        };
        
        for (String[] data : summaryData) {
            Row row = sheet.createRow(rowNum++);
            Cell labelCell = row.createCell(0);
            labelCell.setCellValue(data[0]);
            labelCell.setCellStyle(headerStyle);
            
            Cell valueCell = row.createCell(1);
            valueCell.setCellValue(data[1]);
            valueCell.setCellStyle(dataStyle);
        }
        
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private void createStatusSheet(Sheet sheet, Workbook workbook) {
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Status");
        headerRow.createCell(1).setCellValue("Quantidade");
        headerRow.getCell(0).setCellStyle(headerStyle);
        headerRow.getCell(1).setCellStyle(headerStyle);
        
        int rowNum = 1;
        for (com.seguradora.auditoria.entity.enums.StatusSinistro status : 
             com.seguradora.auditoria.entity.enums.StatusSinistro.values()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(status.getDescricao());
            row.createCell(1).setCellValue(sinistroRepository.countByStatus(status));
        }
        
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private void createRiskSheet(Sheet sheet, Workbook workbook) {
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Classificação de Risco");
        headerRow.createCell(1).setCellValue("Quantidade");
        headerRow.getCell(0).setCellStyle(headerStyle);
        headerRow.getCell(1).setCellStyle(headerStyle);
        
        int rowNum = 1;
        for (com.seguradora.auditoria.entity.enums.ClassificacaoRisco risco : 
             com.seguradora.auditoria.entity.enums.ClassificacaoRisco.values()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(risco.getDescricao());
            row.createCell(1).setCellValue(sinistroRepository.countByClassificacaoRisco(risco));
        }
        
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = createDataStyle(workbook);
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("dd/mm/yyyy"));
        return style;
    }

    private CellStyle createCurrencyStyle(Workbook workbook) {
        CellStyle style = createDataStyle(workbook);
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("R$ #,##0.00"));
        return style;
    }
}