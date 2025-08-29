package com.pclutil.pdf;

import com.pclutil.pcl.PCLDocument;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.awt.geom.Point2D;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;

public class PDFGenerator {
    private static final Logger logger = LoggerFactory.getLogger(PDFGenerator.class);
    
    private final PDDocument document;

    public PDFGenerator() {
        this.document = new PDDocument();
    }

    public void generateFromPCL(PCLDocument pclDocument, OutputStream outputStream) throws IOException {
        try {
            for (PCLDocument.PCLPage pclPage : pclDocument.getPages()) {
                PDPage pdfPage = createPDFPage(pclPage);
                document.addPage(pdfPage);
                
                try (PDPageContentStream contentStream = new PDPageContentStream(document, pdfPage)) {
                    renderPCLPageToPDF(pclPage, contentStream);
                }
            }
            
            document.save(outputStream);
        } finally {
            document.close();
        }
    }

    public void generateFromPCL(PCLDocument pclDocument, File outputFile) throws IOException {
        try {
            for (PCLDocument.PCLPage pclPage : pclDocument.getPages()) {
                PDPage pdfPage = createPDFPage(pclPage);
                document.addPage(pdfPage);
                
                try (PDPageContentStream contentStream = new PDPageContentStream(document, pdfPage)) {
                    renderPCLPageToPDF(pclPage, contentStream);
                }
            }
            
            document.save(outputFile);
        } finally {
            document.close();
        }
    }

    private PDPage createPDFPage(PCLDocument.PCLPage pclPage) {
        Dimension pageSize = pclPage.getSize();
        PDRectangle rectangle = new PDRectangle(pageSize.width, pageSize.height);
        return new PDPage(rectangle);
    }

    private void renderPCLPageToPDF(PCLDocument.PCLPage pclPage, PDPageContentStream contentStream) throws IOException {
        float pageHeight = pclPage.getSize().height;
        
        for (PCLDocument.PCLGraphicsElement element : pclPage.getElements()) {
            renderElement(element, contentStream, pageHeight);
        }
        
        if (!pclPage.getText().isEmpty()) {
            renderText(pclPage.getText(), contentStream, pageHeight);
        }
    }

    private void renderElement(PCLDocument.PCLGraphicsElement element, PDPageContentStream contentStream, float pageHeight) throws IOException {
        Point2D position = element.getPosition();
        float x = (float) position.getX();
        float y = pageHeight - (float) position.getY();
        
        switch (element.getType()) {
            case TEXT:
                renderTextElement(element, contentStream, x, y);
                break;
            case LINE:
                renderLineElement(element, contentStream, x, y);
                break;
            case RECTANGLE:
                renderRectangleElement(element, contentStream, x, y);
                break;
            case CIRCLE:
                renderCircleElement(element, contentStream, x, y);
                break;
            case IMAGE:
                renderImageElement(element, contentStream, x, y);
                break;
            default:
                logger.warn("Unsupported element type: {}", element.getType());
        }
    }

    private void renderTextElement(PCLDocument.PCLGraphicsElement element, PDPageContentStream contentStream, float x, float y) throws IOException {
        String text = element.getData();
        Font font = element.getFont();
        Color color = element.getColor();
        
        PDFont pdfFont = mapFontToPDFont(font);
        float fontSize = font != null ? font.getSize() : 12f;
        
        contentStream.beginText();
        contentStream.setFont(pdfFont, fontSize);
        contentStream.setNonStrokingColor(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f);
        contentStream.newLineAtOffset(x, y);
        contentStream.showText(text);
        contentStream.endText();
    }

    private void renderLineElement(PCLDocument.PCLGraphicsElement element, PDPageContentStream contentStream, float x, float y) throws IOException {
        contentStream.moveTo(x, y);
        contentStream.lineTo(x + 100, y);
        contentStream.stroke();
    }

    private void renderRectangleElement(PCLDocument.PCLGraphicsElement element, PDPageContentStream contentStream, float x, float y) throws IOException {
        contentStream.addRect(x, y, 100, 50);
        contentStream.stroke();
    }

    private void renderCircleElement(PCLDocument.PCLGraphicsElement element, PDPageContentStream contentStream, float x, float y) throws IOException {
        float radius = 25;
        contentStream.moveTo(x + radius, y);
        contentStream.curveTo(x + radius, y + radius * 0.552f, x + radius * 0.552f, y + radius, x, y + radius);
        contentStream.curveTo(x - radius * 0.552f, y + radius, x - radius, y + radius * 0.552f, x - radius, y);
        contentStream.curveTo(x - radius, y - radius * 0.552f, x - radius * 0.552f, y - radius, x, y - radius);
        contentStream.curveTo(x + radius * 0.552f, y - radius, x + radius, y - radius * 0.552f, x + radius, y);
        contentStream.stroke();
    }

    private void renderImageElement(PCLDocument.PCLGraphicsElement element, PDPageContentStream contentStream, float x, float y) throws IOException {
        logger.debug("Image rendering not implemented yet");
    }

    private void renderText(String text, PDPageContentStream contentStream, float pageHeight) throws IOException {
        contentStream.beginText();
        contentStream.setFont(PDType1Font.COURIER, 12);
        contentStream.setNonStrokingColor(0, 0, 0);
        contentStream.newLineAtOffset(50, pageHeight - 50);
        
        String[] lines = text.split("\n");
        for (String line : lines) {
            contentStream.showText(line);
            contentStream.newLineAtOffset(0, -15);
        }
        
        contentStream.endText();
    }

    private PDFont mapFontToPDFont(Font font) {
        if (font == null) {
            return PDType1Font.COURIER;
        }
        
        String fontName = font.getName().toLowerCase();
        
        if (fontName.contains("courier")) {
            if (font.isBold()) {
                return PDType1Font.COURIER_BOLD;
            } else if (font.isItalic()) {
                return PDType1Font.COURIER_OBLIQUE;
            } else if (font.isBold() && font.isItalic()) {
                return PDType1Font.COURIER_BOLD_OBLIQUE;
            } else {
                return PDType1Font.COURIER;
            }
        } else if (fontName.contains("helvetica")) {
            if (font.isBold()) {
                return PDType1Font.HELVETICA_BOLD;
            } else if (font.isItalic()) {
                return PDType1Font.HELVETICA_OBLIQUE;
            } else if (font.isBold() && font.isItalic()) {
                return PDType1Font.HELVETICA_BOLD_OBLIQUE;
            } else {
                return PDType1Font.HELVETICA;
            }
        } else if (fontName.contains("times")) {
            if (font.isBold()) {
                return PDType1Font.TIMES_BOLD;
            } else if (font.isItalic()) {
                return PDType1Font.TIMES_ITALIC;
            } else if (font.isBold() && font.isItalic()) {
                return PDType1Font.TIMES_BOLD_ITALIC;
            } else {
                return PDType1Font.TIMES_ROMAN;
            }
        }
        
        return PDType1Font.COURIER;
    }

    public void close() throws IOException {
        if (document != null) {
            document.close();
        }
    }
}