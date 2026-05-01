package com.catechese.utils;

import com.catechese.model.Classe;
import com.catechese.model.Etudiant;
import com.catechese.model.Note;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletResponse;
import java.awt.Color;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class NoteExportUtil {
    
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    // ==================== PDF NOTES EXPORT ====================
    public void exportNotesToPdf(List<Note> notes, Classe classe, int trimestre, String anneeScolaire,
                                  HttpServletResponse response, String title) throws IOException, DocumentException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=notes_" + classe.getNomC() + "_T" + trimestre + ".pdf");
        
        // Sort notes by student name alphabetically
        List<Note> sortedNotes = notes.stream()
                .sorted(Comparator.comparing((Note n) -> n.getEtudiant().getNom(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(n -> n.getEtudiant().getPrenom(), String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
        
        // A4 Landscape
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();
        
        // Times New Roman fonts
        Font titleFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 14);
        Font headerFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 10);
        Font contentFont = FontFactory.getFont(FontFactory.TIMES, 9);
        Font infoFont = FontFactory.getFont(FontFactory.TIMES, 9);
        
        // Title
        Paragraph titlePara = new Paragraph(title, titleFont);
        titlePara.setAlignment(Element.ALIGN_CENTER);
        document.add(titlePara);
        document.add(new Paragraph(" "));
        
        // Information section
        Paragraph infoPara = new Paragraph();
        infoPara.setAlignment(Element.ALIGN_RIGHT);
        infoPara.add(new Phrase("Date d'édition: " + LocalDate.now().format(DATE_FORMAT) + "\n", infoFont));
        infoPara.add(new Phrase("Classe: " + classe.getNomC() + "\n", infoFont));
        infoPara.add(new Phrase("Trimestre: " + getTrimestreNom(trimestre) + "\n", infoFont));
        infoPara.add(new Phrase("Année scolaire: " + anneeScolaire + "\n", infoFont));
        infoPara.add(new Phrase("Nombre d'étudiants: " + sortedNotes.size() + "\n", infoFont));
        document.add(infoPara);
        document.add(new Paragraph(" "));
        
        // Table with 6 columns
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{0.8f, 3.5f, 3.5f, 2.5f, 2.5f, 2f});
        table.setSpacingBefore(10);
        
        Color headerBgColor = new Color(52, 152, 219);
        
        String[] headers = {"N°", "Nom", "Prénom", "Note Samedi (/20)", "Note Dimanche (/20)", "Moyenne (/20)"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setBackgroundColor(headerBgColor);
            cell.setPadding(6);
            table.addCell(cell);
        }
        
        int numero = 1;
        for (Note note : sortedNotes) {
            Etudiant e = note.getEtudiant();
            Double noteSamedi = note.getNoteSamedi() != null ? note.getNoteSamedi() : 0.0;
            Double noteDimanche = note.getNoteDimanche() != null ? note.getNoteDimanche() : 0.0;
            Double moyenne = note.getTotalNote(); // Utilise la méthode getTotalNote() qui calcule la moyenne
            
            // N°
            PdfPCell cellNum = new PdfPCell(new Phrase(String.valueOf(numero++), contentFont));
            cellNum.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellNum.setPadding(5);
            table.addCell(cellNum);
            
            // Nom
            PdfPCell cellNom = new PdfPCell(new Phrase(e.getNom() != null ? e.getNom() : "", contentFont));
            cellNom.setPadding(5);
            table.addCell(cellNom);
            
            // Prénom
            PdfPCell cellPrenom = new PdfPCell(new Phrase(e.getPrenom() != null ? e.getPrenom() : "", contentFont));
            cellPrenom.setPadding(5);
            table.addCell(cellPrenom);
            
            // Note Samedi
            PdfPCell cellSamedi = new PdfPCell(new Phrase(String.format("%.2f", noteSamedi), contentFont));
            cellSamedi.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellSamedi.setPadding(5);
            table.addCell(cellSamedi);
            
            // Note Dimanche
            PdfPCell cellDimanche = new PdfPCell(new Phrase(String.format("%.2f", noteDimanche), contentFont));
            cellDimanche.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellDimanche.setPadding(5);
            table.addCell(cellDimanche);
            
            // Moyenne
            PdfPCell cellMoyenne = new PdfPCell(new Phrase(String.format("%.2f", moyenne), contentFont));
            cellMoyenne.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellMoyenne.setPadding(5);
            if (moyenne < 10) {
                cellMoyenne.setBackgroundColor(new Color(255, 200, 200));
            } else if (moyenne >= 16) {
                cellMoyenne.setBackgroundColor(new Color(200, 255, 200));
            }
            table.addCell(cellMoyenne);
        }
        
        document.add(table);
        
        // Legend
        Font legendFont = FontFactory.getFont(FontFactory.TIMES, 8);
        Paragraph legend = new Paragraph();
        legend.setAlignment(Element.ALIGN_LEFT);
        legend.setSpacingBefore(10);
        legend.add(new Phrase("Légende: ", FontFactory.getFont(FontFactory.TIMES_BOLD, 8)));
        legend.add(new Phrase("Moyenne < 10 = En difficulté  |  Moyenne ≥ 16 = Excellent", legendFont));
        legend.add(new Phrase("\nCalcul: (Note Samedi + Note Dimanche) / 2", legendFont));
        document.add(legend);
        
        document.close();
    }
    
    // ==================== EXCEL NOTES EXPORT ====================
    public void exportNotesToExcel(List<Note> notes, Classe classe, int trimestre, String anneeScolaire,
                                    HttpServletResponse response, String title) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + title + ".xlsx");
        
        // Sort notes by student name alphabetically
        List<Note> sortedNotes = notes.stream()
                .sorted(Comparator.comparing((Note n) -> n.getEtudiant().getNom(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(n -> n.getEtudiant().getPrenom(), String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Notes_" + classe.getNomC());
        
        // Orientation paysage
        sheet.getPrintSetup().setLandscape(true);
        sheet.getPrintSetup().setPaperSize(PrintSetup.A4_PAPERSIZE);
        
        // Styles
        CellStyle headerStyle = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
        headerFont.setFontName("Times New Roman");
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 11);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        
        CellStyle cellStyle = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font cellFont = workbook.createFont();
        cellFont.setFontName("Times New Roman");
        cellFont.setFontHeightInPoints((short) 10);
        cellStyle.setFont(cellFont);
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        
        CellStyle cellStyleLeft = workbook.createCellStyle();
        cellStyleLeft.setFont(cellFont);
        cellStyleLeft.setAlignment(HorizontalAlignment.LEFT);
        cellStyleLeft.setVerticalAlignment(VerticalAlignment.CENTER);
        
        CellStyle totalGoodStyle = workbook.createCellStyle();
        totalGoodStyle.setFont(cellFont);
        totalGoodStyle.setAlignment(HorizontalAlignment.CENTER);
        totalGoodStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        totalGoodStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        CellStyle totalBadStyle = workbook.createCellStyle();
        totalBadStyle.setFont(cellFont);
        totalBadStyle.setAlignment(HorizontalAlignment.CENTER);
        totalBadStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
        totalBadStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        int rowNum = 0;
        
        // Title row
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("Notes - Classe: " + classe.getNomC() + " - " + getTrimestreNom(trimestre) + " trimestre " + anneeScolaire);
        CellStyle titleStyle = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font titleFont2 = workbook.createFont();
        titleFont2.setFontName("Times New Roman");
        titleFont2.setBold(true);
        titleFont2.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont2);
        titleStyle.setAlignment(HorizontalAlignment.CENTER);
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 5));
        
        rowNum++;
        
        // Info rows
        Row infoRow1 = sheet.createRow(rowNum++);
        infoRow1.createCell(0).setCellValue("Date d'édition: " + LocalDate.now().format(DATE_FORMAT));
        
        Row infoRow2 = sheet.createRow(rowNum++);
        infoRow2.createCell(0).setCellValue("Classe: " + classe.getNomC());
        
        Row infoRow3 = sheet.createRow(rowNum++);
        infoRow3.createCell(0).setCellValue("Trimestre: " + getTrimestreNom(trimestre));
        
        Row infoRow4 = sheet.createRow(rowNum++);
        infoRow4.createCell(0).setCellValue("Année scolaire: " + anneeScolaire);
        
        Row infoRow5 = sheet.createRow(rowNum++);
        infoRow5.createCell(0).setCellValue("Nombre d'étudiants: " + sortedNotes.size());
        infoRow5.createCell(1).setCellValue("Calcul: (Note Samedi + Note Dimanche) / 2");
        
        rowNum++;
        
        // Header row
        Row headerRow = sheet.createRow(rowNum++);
        headerRow.setHeightInPoints(25);
        
        String[] headers = {"N°", "Nom", "Prénom", "Note Samedi (/20)", "Note Dimanche (/20)", "Moyenne (/20)"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, i == 0 ? 1200 : i <= 2 ? 4500 : 2800);
        }
        
        // Data rows
        int numero = 1;
        for (Note note : sortedNotes) {
            Etudiant e = note.getEtudiant();
            Double noteSamedi = note.getNoteSamedi() != null ? note.getNoteSamedi() : 0.0;
            Double noteDimanche = note.getNoteDimanche() != null ? note.getNoteDimanche() : 0.0;
            Double moyenne = note.getTotalNote();
            
            Row row = sheet.createRow(rowNum++);
            row.setHeightInPoints(22);
            
            row.createCell(0).setCellValue(numero++);
            row.getCell(0).setCellStyle(cellStyle);
            row.createCell(1).setCellValue(e.getNom() != null ? e.getNom() : "");
            row.getCell(1).setCellStyle(cellStyleLeft);
            row.createCell(2).setCellValue(e.getPrenom() != null ? e.getPrenom() : "");
            row.getCell(2).setCellStyle(cellStyleLeft);
            row.createCell(3).setCellValue(noteSamedi);
            row.getCell(3).setCellStyle(cellStyle);
            row.createCell(4).setCellValue(noteDimanche);
            row.getCell(4).setCellStyle(cellStyle);
            
            Cell totalCell = row.createCell(5);
            totalCell.setCellValue(moyenne);
            if (moyenne < 10) {
                totalCell.setCellStyle(totalBadStyle);
            } else if (moyenne >= 16) {
                totalCell.setCellStyle(totalGoodStyle);
            } else {
                totalCell.setCellStyle(cellStyle);
            }
        }
        
        workbook.write(response.getOutputStream());
        workbook.close();
    }
    
    // ==================== WORD NOTES EXPORT ====================
    public void exportNotesToWord(List<Note> notes, Classe classe, int trimestre, String anneeScolaire,
                                   HttpServletResponse response, String title) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setHeader("Content-Disposition", "attachment; filename=" + title + ".docx");
        
        // Sort notes by student name alphabetically
        List<Note> sortedNotes = notes.stream()
                .sorted(Comparator.comparing((Note n) -> n.getEtudiant().getNom(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(n -> n.getEtudiant().getPrenom(), String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
        
        XWPFDocument document = new XWPFDocument();
        
        // Orientation paysage A4
        org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr sectPr = document.getDocument().getBody().addNewSectPr();
        org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz pageSz = sectPr.addNewPgSz();
        pageSz.setOrient(org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageOrientation.LANDSCAPE);
        pageSz.setW(16838);
        pageSz.setH(11906);
        
        // Title
        XWPFParagraph titlePara = document.createParagraph();
        titlePara.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun titleRun = titlePara.createRun();
        titleRun.setText("Notes - " + classe.getNomC());
        titleRun.setBold(true);
        titleRun.setFontSize(14);
        titleRun.setFontFamily("Times New Roman");
        
        // Subtitle
        XWPFParagraph subtitlePara = document.createParagraph();
        subtitlePara.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun subtitleRun = subtitlePara.createRun();
        subtitleRun.setText(getTrimestreNom(trimestre) + " trimestre " + anneeScolaire);
        subtitleRun.setFontSize(12);
        subtitleRun.setFontFamily("Times New Roman");
        
        document.createParagraph();
        
        // Information section
        XWPFParagraph infoPara = document.createParagraph();
        infoPara.setAlignment(ParagraphAlignment.RIGHT);
        XWPFRun infoRun = infoPara.createRun();
        infoRun.setFontFamily("Times New Roman");
        infoRun.setFontSize(10);
        infoRun.setText("Date d'édition: " + LocalDate.now().format(DATE_FORMAT));
        infoRun.addCarriageReturn();
        infoRun.setText("Classe: " + classe.getNomC());
        infoRun.addCarriageReturn();
        infoRun.setText("Trimestre: " + getTrimestreNom(trimestre));
        infoRun.addCarriageReturn();
        infoRun.setText("Année scolaire: " + anneeScolaire);
        infoRun.addCarriageReturn();
        infoRun.setText("Nombre d'étudiants: " + sortedNotes.size());
        infoRun.addCarriageReturn();
        infoRun.setText("Calcul: (Note Samedi + Note Dimanche) / 2");
        
        document.createParagraph();
        
        // Table with 6 columns
        XWPFTable table = document.createTable(sortedNotes.size() + 1, 6);
        table.setWidth("100%");
        table.setCellMargins(80, 80, 80, 80);
        
        // Header row
        XWPFTableRow headerRow = table.getRow(0);
        String[] headers = {"N°", "Nom", "Prénom", "Note Samedi (/20)", "Note Dimanche (/20)", "Moyenne (/20)"};
        
        for (int i = 0; i < headers.length; i++) {
            XWPFTableCell cell = headerRow.getCell(i);
            cell.setText(headers[i]);
            XWPFParagraph cellPara = cell.getParagraphs().get(0);
            cellPara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun cellRun = cellPara.createRun();
            cellRun.setBold(true);
            cellRun.setFontSize(11);
            cellRun.setFontFamily("Times New Roman");
        }
        
        // Data rows
        int numero = 1;
        for (int i = 0; i < sortedNotes.size(); i++) {
            Note note = sortedNotes.get(i);
            Etudiant e = note.getEtudiant();
            Double noteSamedi = note.getNoteSamedi() != null ? note.getNoteSamedi() : 0.0;
            Double noteDimanche = note.getNoteDimanche() != null ? note.getNoteDimanche() : 0.0;
            Double moyenne = note.getTotalNote();
            
            XWPFTableRow row = table.getRow(i + 1);
            
            XWPFTableCell cell0 = row.getCell(0);
            cell0.setText(String.valueOf(numero++));
            XWPFParagraph cellPara0 = cell0.getParagraphs().get(0);
            cellPara0.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFTableCell cell1 = row.getCell(1);
            cell1.setText(e.getNom() != null ? e.getNom() : "");
            
            XWPFTableCell cell2 = row.getCell(2);
            cell2.setText(e.getPrenom() != null ? e.getPrenom() : "");
            
            XWPFTableCell cell3 = row.getCell(3);
            cell3.setText(String.format("%.2f", noteSamedi));
            XWPFParagraph cellPara3 = cell3.getParagraphs().get(0);
            cellPara3.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFTableCell cell4 = row.getCell(4);
            cell4.setText(String.format("%.2f", noteDimanche));
            XWPFParagraph cellPara4 = cell4.getParagraphs().get(0);
            cellPara4.setAlignment(ParagraphAlignment.CENTER);
            
            XWPFTableCell cell5 = row.getCell(5);
            cell5.setText(String.format("%.2f", moyenne));
            XWPFParagraph cellPara5 = cell5.getParagraphs().get(0);
            cellPara5.setAlignment(ParagraphAlignment.CENTER);
        }
        
        // Legend
        document.createParagraph();
        XWPFParagraph legendPara = document.createParagraph();
        XWPFRun legendRun = legendPara.createRun();
        legendRun.setFontFamily("Times New Roman");
        legendRun.setFontSize(9);
        legendRun.setText("Légende: Moyenne < 10 = En difficulté  |  Moyenne ≥ 16 = Excellent");
        
        document.write(response.getOutputStream());
        document.close();
    }
    
    private String getTrimestreNom(int trimestre) {
        switch (trimestre) {
            case 1: return "1er";
            case 2: return "2ème";
            case 3: return "3ème";
            default: return trimestre + "ème";
        }
    }
}