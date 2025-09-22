package com.securewiper.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;

import java.io.File;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class CertificateGenerator {

    public Map<String, Object> generateCertificate(File wipedFile) throws Exception {
        Map<String, Object> cert = new HashMap<>();
        cert.put("fileName", wipedFile.getName());
        cert.put("wipedAt", LocalDateTime.now().toString());

        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(cert.toString().getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        cert.put("signature", sb.toString());

        return cert;
    }

    public void saveAsJSON(Map<String, Object> cert, File output) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.writerWithDefaultPrettyPrinter().writeValue(output, cert);
    }

    public void saveAsPDF(Map<String, Object> cert, File output) throws Exception {
        PdfWriter writer = new PdfWriter(new FileOutputStream(output));
        Document doc = new Document(new com.itextpdf.kernel.pdf.PdfDocument(writer));

        doc.add(new Paragraph("Secure Wipe Certificate"));
        doc.add(new Paragraph("File: " + cert.get("fileName")));
        doc.add(new Paragraph("Wiped At: " + cert.get("wipedAt")));
        doc.add(new Paragraph("Signature: " + cert.get("signature")));

        doc.close();
    }
}
