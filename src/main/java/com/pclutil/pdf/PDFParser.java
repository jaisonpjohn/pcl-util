package com.pclutil.pdf;

import com.pclutil.pcl.PCLDocument;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class PDFParser {
    private static final Logger logger = LoggerFactory.getLogger(PDFParser.class);

    public PCLDocument parsePDF(File pdfFile) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            return convertPDFToPCLDocument(document);
        }
    }

    public PCLDocument parsePDF(InputStream inputStream) throws IOException {
        try (PDDocument document = PDDocument.load(inputStream)) {
            return convertPDFToPCLDocument(document);
        }
    }

    private PCLDocument convertPDFToPCLDocument(PDDocument pdfDocument) throws IOException {
        PCLDocument pclDocument = new PCLDocument();
        
        PDFTextStripper textStripper = new PDFTextStripper();
        
        Iterable<PDPage> pages = pdfDocument.getPages();
        
        int pageNumber = 1;
        for (PDPage page : pages) {
            textStripper.setStartPage(pageNumber);
            textStripper.setEndPage(pageNumber);
            String pageText = textStripper.getText(pdfDocument);
            
            PCLDocument.PCLPage pclPage = convertPDFPageToPCLPage(page, pageText);
            pclDocument.addPage(pclPage);
            pageNumber++;
        }
        
        return pclDocument;
    }

    private PCLDocument.PCLPage convertPDFPageToPCLPage(PDPage pdfPage, String text) {
        PDRectangle mediaBox = pdfPage.getMediaBox();
        Dimension pageSize = new Dimension((int) mediaBox.getWidth(), (int) mediaBox.getHeight());
        
        PCLDocument.PCLPage pclPage = new PCLDocument.PCLPage(pageSize, text);
        
        logger.debug("Converted PDF page to PCL page with dimensions: {}x{}", pageSize.width, pageSize.height);
        
        return pclPage;
    }
}