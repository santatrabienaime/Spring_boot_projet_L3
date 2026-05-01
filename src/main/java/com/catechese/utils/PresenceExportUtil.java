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
import java.util.List;

@Component
public class PresenceExportUtil {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MMMM yyyy");

    // ==================== PDF FICHE DE PRÉSENCE ====================
    public void exportPresenceToPdf(List<Etudiant> etudiants, HttpServletResponse response, String title, int mois, int annee, 
                                     Integer classeId, Integer quartierId, Integer fikambananaId,
                                     String nomClasse, String nomQuartier, String nomFikambanana) throws IOException, DocumentException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=presence_" + mois + "_" + annee + ".pdf");

        // Page en paysage A4
        com.lowagie.text.Document document = new com.lowagie.text.Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // Police Times New Roman taille 11
        Font titleFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 14);
        Font headerFont = FontFactory.getFont(FontFactory.TIMES_BOLD, 10);
        Font contentFont = FontFactory.getFont(FontFactory.TIMES, 9);
        Font infoFont = FontFactory.getFont(FontFactory.TIMES, 9);

        // Titre
        Paragraph titlePara = new Paragraph(title, titleFont);
        titlePara.setAlignment(Element.ALIGN_CENTER);
        document.add(titlePara);
        document.add(new Paragraph(" "));

        // Informations en haut à droite
        Paragraph infoPara = new Paragraph();
        infoPara.setAlignment(Element.ALIGN_RIGHT);
        infoPara.add(new Phrase("Date d'édition: " + LocalDate.now().format(DATE_FORMAT) + "\n", infoFont));
        infoPara.add(new Phrase("Mois: " + getMoisNom(mois) + " " + annee + "\n", infoFont));
        infoPara.add(new Phrase("Nombre d'étudiants: " + etudiants.size() + "\n", infoFont));
        
        if (nomClasse != null && !nomClasse.isEmpty()) {
            infoPara.add(new Phrase("Classe: " + nomClasse + "\n", infoFont));
        }
        if (nomQuartier != null && !nomQuartier.isEmpty()) {
            infoPara.add(new Phrase("Quartier: " + nomQuartier + "\n", infoFont));
        }
        if (nomFikambanana != null && !nomFikambanana.isEmpty()) {
            infoPara.add(new Phrase("Fikambanana: " + nomFikambanana + "\n", infoFont));
        }
        
        document.add(infoPara);
        document.add(new Paragraph(" "));

        int nbJours = getNbJoursDansMois(mois, annee);
        
        // Tableau avec toutes les colonnes (N°, Nom, Prénom + jours du mois)
        PdfPTable table = new PdfPTable(3 + nbJours);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(10);
        
        // Définition des largeurs - TOUS LES JOURS ONT LA MÊME LARGEUR
        float[] largeurs = new float[3 + nbJours];
        largeurs[0] = 0.8f;  // N°
        largeurs[1] = 3.5f;  // Nom
        largeurs[2] = 3.5f;  // Prénom
        float largeurJour = 0.7f; // Tous les jours ont exactement la même largeur
        for (int i = 3; i < 3 + nbJours; i++) {
            largeurs[i] = largeurJour;
        }
        table.setWidths(largeurs);

        Color headerBgColor = new Color(52, 152, 219);
        
        // En-tête N°
        PdfPCell cell = new PdfPCell(new Phrase("N°", headerFont));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(headerBgColor);
        cell.setPadding(6);
        table.addCell(cell);
        
        // En-tête Nom
        cell = new PdfPCell(new Phrase("Nom", headerFont));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(headerBgColor);
        cell.setPadding(6);
        table.addCell(cell);
        
        // En-tête Prénom
        cell = new PdfPCell(new Phrase("Prénom", headerFont));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(headerBgColor);
        cell.setPadding(6);
        table.addCell(cell);
        
        // En-têtes des jours (tous de taille égale)
        for (int j = 1; j <= nbJours; j++) {
            cell = new PdfPCell(new Phrase(String.valueOf(j), headerFont));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setBackgroundColor(headerBgColor);
            cell.setPadding(5);
            table.addCell(cell);
        }

        // Données
        int numero = 1;
        for (Etudiant e : etudiants) {
            // N°
            PdfPCell cellNum = new PdfPCell(new Phrase(String.valueOf(numero++), contentFont));
            cellNum.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellNum.setVerticalAlignment(Element.ALIGN_MIDDLE);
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
            
            // Jours du mois (cases vides)
            for (int j = 1; j <= nbJours; j++) {
                PdfPCell cellJour = new PdfPCell(new Phrase("", contentFont));
                cellJour.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellJour.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cellJour.setPadding(4);
                table.addCell(cellJour);
            }
        }

        document.add(table);
        
        // Légende en bas de page
        Font legendFont = FontFactory.getFont(FontFactory.TIMES, 8);
        Paragraph legend = new Paragraph();
        legend.setAlignment(Element.ALIGN_LEFT);
        legend.setSpacingBefore(10);
        legend.add(new Phrase("Légende: ", FontFactory.getFont(FontFactory.TIMES_BOLD, 8)));
        legend.add(new Phrase("X = Présent  |  A = Absent  |  R = Retard  |  M = Motif  |  C = Congé", legendFont));
        document.add(legend);
        
        document.close();
    }

    // ==================== EXCEL FICHE DE PRÉSENCE ====================
    public void exportPresenceToExcel(List<Etudiant> etudiants, HttpServletResponse response, String title, int mois, int annee,
                                       Integer classeId, Integer quartierId, Integer fikambananaId,
                                       String nomClasse, String nomQuartier, String nomFikambanana) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=presence_" + mois + "_" + annee + ".xlsx");

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(title.length() > 31 ? title.substring(0, 31) : title);
        
        // Orientation paysage
        sheet.getPrintSetup().setLandscape(true);
        sheet.getPrintSetup().setPaperSize(org.apache.poi.ss.usermodel.PrintSetup.A4_PAPERSIZE);
        
        // Style d'en-tête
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
        
        int nbJours = getNbJoursDansMois(mois, annee);
        int rowNum = 0;
        
        // Lignes d'information
        CellStyle infoStyle = workbook.createCellStyle();
        infoStyle.setFont(headerFont);
        
        if (nomClasse != null && !nomClasse.isEmpty()) {
            org.apache.poi.ss.usermodel.Row infoRow = sheet.createRow(rowNum++);
            org.apache.poi.ss.usermodel.Cell infoCell = infoRow.createCell(0);
            infoCell.setCellValue("Classe: " + nomClasse);
            infoCell.setCellStyle(infoStyle);
        }
        if (nomQuartier != null && !nomQuartier.isEmpty()) {
            org.apache.poi.ss.usermodel.Row infoRow = sheet.createRow(rowNum++);
            org.apache.poi.ss.usermodel.Cell infoCell = infoRow.createCell(0);
            infoCell.setCellValue("Quartier: " + nomQuartier);
            infoCell.setCellStyle(infoStyle);
        }
        if (nomFikambanana != null && !nomFikambanana.isEmpty()) {
            org.apache.poi.ss.usermodel.Row infoRow = sheet.createRow(rowNum++);
            org.apache.poi.ss.usermodel.Cell infoCell = infoRow.createCell(0);
            infoCell.setCellValue("Fikambanana: " + nomFikambanana);
            infoCell.setCellStyle(infoStyle);
        }
        
        rowNum++;
        
        // En-têtes
        org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(rowNum++);
        headerRow.setHeightInPoints(25);
        
        headerRow.createCell(0).setCellValue("N°");
        headerRow.getCell(0).setCellStyle(headerStyle);
        sheet.setColumnWidth(0, 1200);
        
        headerRow.createCell(1).setCellValue("Nom");
        headerRow.getCell(1).setCellStyle(headerStyle);
        sheet.setColumnWidth(1, 4500);
        
        headerRow.createCell(2).setCellValue("Prénom");
        headerRow.getCell(2).setCellStyle(headerStyle);
        sheet.setColumnWidth(2, 4500);
        
        // Jours du mois - tous de largeur égale
        for (int j = 1; j <= nbJours; j++) {
            headerRow.createCell(2 + j).setCellValue(String.valueOf(j));
            headerRow.getCell(2 + j).setCellStyle(headerStyle);
            sheet.setColumnWidth(2 + j, 1200);
        }
        
        // Données
        int numero = 1;
        for (Etudiant e : etudiants) {
            org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
            row.setHeightInPoints(22);
            
            row.createCell(0).setCellValue(numero++);
            row.getCell(0).setCellStyle(cellStyle);
            row.createCell(1).setCellValue(e.getNom() != null ? e.getNom() : "");
            row.getCell(1).setCellStyle(cellStyle);
            row.createCell(2).setCellValue(e.getPrenom() != null ? e.getPrenom() : "");
            row.getCell(2).setCellStyle(cellStyle);
            
            for (int j = 1; j <= nbJours; j++) {
                row.createCell(2 + j).setCellValue("");
                row.getCell(2 + j).setCellStyle(cellStyle);
            }
        }
        
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    // ==================== WORD FICHE DE PRÉSENCE ====================
    public void exportPresenceToWord(List<Etudiant> etudiants, HttpServletResponse response, String title, int mois, int annee,
                                      Integer classeId, Integer quartierId, Integer fikambananaId,
                                      String nomClasse, String nomQuartier, String nomFikambanana) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setHeader("Content-Disposition", "attachment; filename=presence_" + mois + "_" + annee + ".docx");

        XWPFDocument document = new XWPFDocument();
        
        // Orientation paysage A4
        org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr sectPr = document.getDocument().getBody().addNewSectPr();
        org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz pageSz = sectPr.addNewPgSz();
        pageSz.setOrient(org.openxmlformats.schemas.wordprocessingml.x2006.main.STPageOrientation.LANDSCAPE);
        pageSz.setW(16838);
        pageSz.setH(11906);
        
        int nbJours = getNbJoursDansMois(mois, annee);
        
        // Titre
        XWPFParagraph titlePara = document.createParagraph();
        titlePara.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun titleRun = titlePara.createRun();
        titleRun.setText(title);
        titleRun.setBold(true);
        titleRun.setFontSize(14);
        titleRun.setFontFamily("Times New Roman");
        titleRun.setColor("2c3e50");
        
        document.createParagraph();
        
        // Informations
        XWPFParagraph infoPara = document.createParagraph();
        infoPara.setAlignment(ParagraphAlignment.RIGHT);
        XWPFRun infoRun = infoPara.createRun();
        infoRun.setFontFamily("Times New Roman");
        infoRun.setFontSize(10);
        infoRun.setText("Date d'édition: " + LocalDate.now().format(DATE_FORMAT));
        infoRun.addCarriageReturn();
        infoRun.setText("Mois: " + getMoisNom(mois) + " " + annee);
        infoRun.addCarriageReturn();
        infoRun.setText("Nombre d'étudiants: " + etudiants.size());
        
        if (nomClasse != null && !nomClasse.isEmpty()) {
            infoRun.addCarriageReturn();
            infoRun.setText("Classe: " + nomClasse);
        }
        if (nomQuartier != null && !nomQuartier.isEmpty()) {
            infoRun.addCarriageReturn();
            infoRun.setText("Quartier: " + nomQuartier);
        }
        if (nomFikambanana != null && !nomFikambanana.isEmpty()) {
            infoRun.addCarriageReturn();
            infoRun.setText("Fikambanana: " + nomFikambanana);
        }
        
        document.createParagraph();
        
        // Tableau
        XWPFTable table = document.createTable(etudiants.size() + 1, 3 + nbJours);
        table.setWidth("100%");
        table.setCellMargins(80, 80, 80, 80);
        
        // En-têtes
        XWPFTableRow headerRow = table.getRow(0);
        
        XWPFTableCell cell0 = headerRow.getCell(0);
        cell0.setText("N°");
        XWPFParagraph cellPara0 = cell0.getParagraphs().get(0);
        cellPara0.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun cellRun0 = cellPara0.createRun();
        cellRun0.setBold(true);
        cellRun0.setFontSize(11);
        cellRun0.setFontFamily("Times New Roman");
        
        XWPFTableCell cell1 = headerRow.getCell(1);
        cell1.setText("Nom");
        XWPFParagraph cellPara1 = cell1.getParagraphs().get(0);
        cellPara1.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun cellRun1 = cellPara1.createRun();
        cellRun1.setBold(true);
        cellRun1.setFontSize(11);
        cellRun1.setFontFamily("Times New Roman");
        
        XWPFTableCell cell2 = headerRow.getCell(2);
        cell2.setText("Prénom");
        XWPFParagraph cellPara2 = cell2.getParagraphs().get(0);
        cellPara2.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun cellRun2 = cellPara2.createRun();
        cellRun2.setBold(true);
        cellRun2.setFontSize(11);
        cellRun2.setFontFamily("Times New Roman");
        
        for (int j = 1; j <= nbJours; j++) {
            XWPFTableCell cell = headerRow.getCell(2 + j);
            cell.setText(String.valueOf(j));
            XWPFParagraph cellPara = cell.getParagraphs().get(0);
            cellPara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun cellRun = cellPara.createRun();
            cellRun.setBold(true);
            cellRun.setFontSize(11);
            cellRun.setFontFamily("Times New Roman");
        }
        
        // Données
        int numero = 1;
        for (int i = 0; i < etudiants.size(); i++) {
            Etudiant e = etudiants.get(i);
            XWPFTableRow row = table.getRow(i + 1);
            
            row.getCell(0).setText(String.valueOf(numero++));
            row.getCell(1).setText(e.getNom() != null ? e.getNom() : "");
            row.getCell(2).setText(e.getPrenom() != null ? e.getPrenom() : "");
            
            for (int j = 1; j <= nbJours; j++) {
                row.getCell(2 + j).setText("");
            }
        }
        
        // Légende
        document.createParagraph();
        XWPFParagraph legendPara = document.createParagraph();
        XWPFRun legendRun = legendPara.createRun();
        legendRun.setFontFamily("Times New Roman");
        legendRun.setFontSize(9);
        legendRun.setText("Légende: X = Présent  |  A = Absent  |  R = Retard  |  M = Motif  |  C = Congé");
        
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