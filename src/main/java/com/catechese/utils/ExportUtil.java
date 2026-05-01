package com.catechese.utils;

import com.catechese.model.Etudiant;
import com.lowagie.text.*;
import com.lowagie.text.Font;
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
import java.util.Map;

@Component
public class ExportUtil {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MMMM yyyy");

    // ==================== EXPORT LISTE ÉTUDIANTS ====================

    // --- PDF (Liste des étudiants avec numérotation) ---
    public void exportToPdf(List<Etudiant> etudiants, HttpServletResponse response, String title) throws IOException, DocumentException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=etudiants.pdf");

        // Tri par ordre alphabétique sur le nom puis prénom
        List<Etudiant> sortedList = etudiants.stream()
                .sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER))
                .toList();

        // Page en paysage A4
        com.lowagie.text.Document document = new com.lowagie.text.Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // Titre
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Paragraph titlePara = new Paragraph(title, titleFont);
        titlePara.setAlignment(Element.ALIGN_CENTER);
        document.add(titlePara);
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Date d'export: " + LocalDate.now().format(DATE_FORMAT), 
                FontFactory.getFont(FontFactory.HELVETICA, 10)));
        document.add(new Paragraph(" "));

        // Tableau - 12 colonnes (N° + 11 colonnes sans ID)
        PdfPTable table = new PdfPTable(12);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1, 3, 3, 2, 2.5f, 3, 3, 3, 2.5f, 3, 3, 3});

        String[] headers = {"N°", "Nom", "Prénom", "Sexe", "Date Naiss", "Lieu Naiss", 
                            "Adresse", "Tél Parent", "Date Baptême", "Classe", "Quartier", "Fikambanana"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBackgroundColor(new Color(52, 152, 219));
            cell.setPadding(5);
            table.addCell(cell);
        }

        int numero = 1;
        for (Etudiant e : sortedList) {
            table.addCell(String.valueOf(numero++));
            table.addCell(e.getNom() != null ? e.getNom() : "");
            table.addCell(e.getPrenom() != null ? e.getPrenom() : "");
            table.addCell(e.getSexe() != null ? e.getSexe().toString() : "");
            table.addCell(e.getDateNaiss() != null ? e.getDateNaiss().format(DATE_FORMAT) : "");
            table.addCell(e.getLieuNaiss() != null ? e.getLieuNaiss() : "");
            table.addCell(e.getAdresse() != null ? e.getAdresse() : "");
            table.addCell(e.getTelephoneParent() != null ? e.getTelephoneParent() : "");
            table.addCell(e.getDateBapteme() != null ? e.getDateBapteme().format(DATE_FORMAT) : "");
            table.addCell(e.getClasse() != null ? e.getClasse().getNomC() : "");
            table.addCell(e.getQuartier() != null ? e.getQuartier().getNomQuar() : "");
            table.addCell(e.getFikambanana() != null ? e.getFikambanana().getNomFik() : "");
        }

        document.add(table);
        document.close();
    }

    // --- Excel (Liste des étudiants avec numérotation) ---
    public void exportToExcel(List<Etudiant> etudiants, HttpServletResponse response, String title) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=etudiants.xlsx");

        // Tri par ordre alphabétique
        List<Etudiant> sortedList = etudiants.stream()
                .sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER))
                .toList();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(title.length() > 31 ? title.substring(0, 31) : title);
        
        // Orientation paysage
        sheet.getPrintSetup().setLandscape(true);
        sheet.getPrintSetup().setPaperSize(org.apache.poi.ss.usermodel.PrintSetup.A4_PAPERSIZE);

        // Style d'en-tête
        CellStyle headerStyle = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerFont.setFontHeightInPoints((short) 11);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        String[] headers = {"N°", "Nom", "Prénom", "Sexe", "Date Naiss", "Lieu Naiss", 
                            "Adresse", "Tél Parent", "Date Baptême", "Classe", "Quartier", "Fikambanana"};
        org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
        headerRow.setHeightInPoints(25);
        for (int i = 0; i < headers.length; i++) {
            org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;
        int numero = 1;
        for (Etudiant e : sortedList) {
            org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(numero++);
            row.createCell(1).setCellValue(e.getNom() != null ? e.getNom() : "");
            row.createCell(2).setCellValue(e.getPrenom() != null ? e.getPrenom() : "");
            row.createCell(3).setCellValue(e.getSexe() != null ? e.getSexe().toString() : "");
            row.createCell(4).setCellValue(e.getDateNaiss() != null ? e.getDateNaiss().format(DATE_FORMAT) : "");
            row.createCell(5).setCellValue(e.getLieuNaiss() != null ? e.getLieuNaiss() : "");
            row.createCell(6).setCellValue(e.getAdresse() != null ? e.getAdresse() : "");
            row.createCell(7).setCellValue(e.getTelephoneParent() != null ? e.getTelephoneParent() : "");
            row.createCell(8).setCellValue(e.getDateBapteme() != null ? e.getDateBapteme().format(DATE_FORMAT) : "");
            row.createCell(9).setCellValue(e.getClasse() != null ? e.getClasse().getNomC() : "");
            row.createCell(10).setCellValue(e.getQuartier() != null ? e.getQuartier().getNomQuar() : "");
            row.createCell(11).setCellValue(e.getFikambanana() != null ? e.getFikambanana().getNomFik() : "");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // --- Word (Liste des étudiants avec numérotation) ---
    public void exportToWord(List<Etudiant> etudiants, HttpServletResponse response, String title) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setHeader("Content-Disposition", "attachment; filename=etudiants.docx");

        // Tri par ordre alphabétique
        List<Etudiant> sortedList = etudiants.stream()
                .sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER))
                .toList();

        XWPFDocument document = new XWPFDocument();
        
        // Orientation paysage
        org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr sectPr = document.getDocument().getBody().addNewSectPr();
        org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz pageSz = sectPr.addNewPgSz();
        pageSz.setOrient(org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageOrientation.LANDSCAPE);
        pageSz.setW(16838);
        pageSz.setH(11906);

        // Titre
        XWPFParagraph titlePara = document.createParagraph();
        titlePara.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun titleRun = titlePara.createRun();
        titleRun.setText(title);
        titleRun.setBold(true);
        titleRun.setFontSize(18);
        titleRun.setColor("2c3e50");

        document.createParagraph();

        // Date d'export
        XWPFParagraph datePara = document.createParagraph();
        datePara.setAlignment(ParagraphAlignment.RIGHT);
        XWPFRun dateRun = datePara.createRun();
        dateRun.setText("Exporté le: " + LocalDate.now().format(DATE_FORMAT));
        dateRun.setFontSize(10);

        document.createParagraph();

        // Tableau - 12 colonnes (N° + 11 colonnes)
        XWPFTable table = document.createTable(sortedList.size() + 1, 12);
        table.setWidth("100%");
        table.setCellMargins(100, 100, 100, 100);

        String[] headers = {"N°", "Nom", "Prénom", "Sexe", "Date Naiss", "Lieu Naiss", 
                            "Adresse", "Tél Parent", "Date Baptême", "Classe", "Quartier", "Fikambanana"};
        XWPFTableRow headerRow = table.getRow(0);
        for (int i = 0; i < headers.length; i++) {
            XWPFTableCell cell = headerRow.getCell(i);
            cell.setText(headers[i]);
            XWPFParagraph cellPara = cell.getParagraphs().get(0);
            cellPara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun cellRun = cellPara.createRun();
            cellRun.setBold(true);
            cellRun.setFontSize(11);
        }

        int numero = 1;
        for (int i = 0; i < sortedList.size(); i++) {
            Etudiant e = sortedList.get(i);
            XWPFTableRow row = table.getRow(i + 1);
            row.getCell(0).setText(String.valueOf(numero++));
            row.getCell(1).setText(e.getNom() != null ? e.getNom() : "");
            row.getCell(2).setText(e.getPrenom() != null ? e.getPrenom() : "");
            row.getCell(3).setText(e.getSexe() != null ? e.getSexe().toString() : "");
            row.getCell(4).setText(e.getDateNaiss() != null ? e.getDateNaiss().format(DATE_FORMAT) : "");
            row.getCell(5).setText(e.getLieuNaiss() != null ? e.getLieuNaiss() : "");
            row.getCell(6).setText(e.getAdresse() != null ? e.getAdresse() : "");
            row.getCell(7).setText(e.getTelephoneParent() != null ? e.getTelephoneParent() : "");
            row.getCell(8).setText(e.getDateBapteme() != null ? e.getDateBapteme().format(DATE_FORMAT) : "");
            row.getCell(9).setText(e.getClasse() != null ? e.getClasse().getNomC() : "");
            row.getCell(10).setText(e.getQuartier() != null ? e.getQuartier().getNomQuar() : "");
            row.getCell(11).setText(e.getFikambanana() != null ? e.getFikambanana().getNomFik() : "");
        }

        document.write(response.getOutputStream());
        document.close();
    }

    // ==================== EXPORT FICHE DE PRÉSENCE ====================

    // --- PDF Fiche de présence ---
    public void exportPresenceToPdf(List<Etudiant> etudiants, HttpServletResponse response, String title, Map<Integer, Boolean> presenceMap) throws IOException, DocumentException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=presence.pdf");

        // Tri par ordre alphabétique
        List<Etudiant> sortedList = etudiants.stream()
                .sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER))
                .toList();

        com.lowagie.text.Document document = new com.lowagie.text.Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Paragraph titlePara = new Paragraph(title, titleFont);
        titlePara.setAlignment(Element.ALIGN_CENTER);
        document.add(titlePara);
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Date: " + LocalDate.now().format(DATE_FORMAT), FontFactory.getFont(FontFactory.HELVETICA, 10)));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1, 4, 4, 3, 3});

        String[] headers = {"N°", "Nom", "Prénom", "Signature", "Observations"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBackgroundColor(new Color(52, 152, 219));
            cell.setPadding(5);
            table.addCell(cell);
        }

        int numero = 1;
        for (Etudiant e : sortedList) {
            table.addCell(String.valueOf(numero++));
            table.addCell(e.getNom() != null ? e.getNom() : "");
            table.addCell(e.getPrenom() != null ? e.getPrenom() : "");
            table.addCell("_________________");
            table.addCell("_________________");
        }

        document.add(table);
        
        Font legendFont = FontFactory.getFont(FontFactory.HELVETICA, 8);
        Paragraph legend = new Paragraph();
        legend.setAlignment(Element.ALIGN_LEFT);
        legend.add(new Phrase("Légende: X = Présent, A = Absent, R = Retard, M = Motif, C = Congé", legendFont));
        document.add(legend);
        
        document.close();
    }

    // --- Excel Fiche de présence ---
    public void exportPresenceToExcel(List<Etudiant> etudiants, HttpServletResponse response, String title) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=presence.xlsx");

        // Tri par ordre alphabétique
        List<Etudiant> sortedList = etudiants.stream()
                .sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER))
                .toList();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(title.length() > 31 ? title.substring(0, 31) : title);
        
        sheet.getPrintSetup().setLandscape(true);
        sheet.getPrintSetup().setPaperSize(org.apache.poi.ss.usermodel.PrintSetup.A4_PAPERSIZE);

        CellStyle headerStyle = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        String[] headers = {"N°", "Nom", "Prénom", "Présent (X)", "Absent (A)", "Retard (R)", "Observations"};
        org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;
        int numero = 1;
        for (Etudiant e : sortedList) {
            org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(numero++);
            row.createCell(1).setCellValue(e.getNom() != null ? e.getNom() : "");
            row.createCell(2).setCellValue(e.getPrenom() != null ? e.getPrenom() : "");
            row.createCell(3).setCellValue("");
            row.createCell(4).setCellValue("");
            row.createCell(5).setCellValue("");
            row.createCell(6).setCellValue("");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // --- Word Fiche de présence ---
    public void exportPresenceToWord(List<Etudiant> etudiants, HttpServletResponse response, String title) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setHeader("Content-Disposition", "attachment; filename=presence.docx");

        // Tri par ordre alphabétique
        List<Etudiant> sortedList = etudiants.stream()
                .sorted(Comparator.comparing(Etudiant::getNom, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Etudiant::getPrenom, String.CASE_INSENSITIVE_ORDER))
                .toList();

        XWPFDocument document = new XWPFDocument();
        
        // Orientation paysage
        org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr sectPr = document.getDocument().getBody().addNewSectPr();
        org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz pageSz = sectPr.addNewPgSz();
        pageSz.setOrient(org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageOrientation.LANDSCAPE);
        pageSz.setW(16838);
        pageSz.setH(11906);

        XWPFParagraph titlePara = document.createParagraph();
        titlePara.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun titleRun = titlePara.createRun();
        titleRun.setText(title);
        titleRun.setBold(true);
        titleRun.setFontSize(18);

        document.createParagraph();

        XWPFParagraph datePara = document.createParagraph();
        datePara.setAlignment(ParagraphAlignment.RIGHT);
        XWPFRun dateRun = datePara.createRun();
        dateRun.setText("Date: " + LocalDate.now().format(DATE_FORMAT));
        dateRun.setFontSize(10);

        document.createParagraph();

        XWPFTable table = document.createTable(sortedList.size() + 1, 7);
        table.setWidth("100%");

        String[] headers = {"N°", "Nom", "Prénom", "Présent (X)", "Absent (A)", "Retard (R)", "Observations"};
        XWPFTableRow headerRow = table.getRow(0);
        for (int i = 0; i < headers.length; i++) {
            XWPFTableCell cell = headerRow.getCell(i);
            cell.setText(headers[i]);
            XWPFParagraph cellPara = cell.getParagraphs().get(0);
            cellPara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun cellRun = cellPara.createRun();
            cellRun.setBold(true);
            cellRun.setFontSize(11);
        }

        int numero = 1;
        for (int i = 0; i < sortedList.size(); i++) {
            Etudiant e = sortedList.get(i);
            XWPFTableRow row = table.getRow(i + 1);
            row.getCell(0).setText(String.valueOf(numero++));
            row.getCell(1).setText(e.getNom() != null ? e.getNom() : "");
            row.getCell(2).setText(e.getPrenom() != null ? e.getPrenom() : "");
            row.getCell(3).setText("");
            row.getCell(4).setText("");
            row.getCell(5).setText("");
            row.getCell(6).setText("");
        }

        document.write(response.getOutputStream());
        document.close();
    }

    private String getMoisNom(int mois) {
        String[] moisNoms = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin", 
                             "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        return moisNoms[mois - 1];
    }
    
    private int getNbJoursDansMois(int mois, int annee) {
        int[] joursParMois = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        if (mois == 2 && isBissextile(annee)) {
            return 29;
        }
        return joursParMois[mois - 1];
    }
    
    private boolean isBissextile(int annee) {
        return (annee % 4 == 0 && annee % 100 != 0) || (annee % 400 == 0);
    }
}