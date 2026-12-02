package com.rh.employee_profil_control;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.web.multipart.MultipartFile;

public class PdfReader {
    public static String lireTexte(MultipartFile fichier) throws Exception {
        byte[] bytes = fichier.getBytes();
        PDDocument document = Loader.loadPDF(bytes);
        PDFTextStripper stripper = new PDFTextStripper();
        String texte = stripper.getText(document);
        document.close();
        return texte;
    }  
}


