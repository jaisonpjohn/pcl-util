package com.pclutil.pcl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.awt.geom.Point2D;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class PCLInterpreter {
    private static final Logger logger = LoggerFactory.getLogger(PCLInterpreter.class);
    
    private final PCLDocument document;
    private PCLDocument.PCLGraphicsState graphicsState;
    private PCLDocument.PCLPage currentPage;

    public PCLInterpreter() {
        this.document = new PCLDocument();
        this.graphicsState = new PCLDocument.PCLGraphicsState();
        this.currentPage = null;
    }

    public PCLDocument interpret(InputStream inputStream) throws IOException {
        PCLParser parser = new PCLParser(inputStream);
        List<PCLCommand> commands = parser.parseAll();
        
        for (PCLCommand command : commands) {
            processCommand(command);
        }
        
        if (currentPage != null) {
            document.addPage(currentPage);
        }
        
        parser.close();
        return document;
    }

    private void processCommand(PCLCommand command) {
        logger.debug("Processing command: {}", command);
        
        switch (command.getType()) {
            case ESCAPE_SEQUENCE:
                processEscapeSequence(command);
                break;
            case CONTROL_CODE:
                processControlCode(command);
                break;
            case PRINTABLE_DATA:
                processPrintableData(command);
                break;
        }
    }

    private void processEscapeSequence(PCLCommand command) {
        String prefix = command.getPrefix();
        String value = command.getValue();
        char terminator = command.getTerminator();
        
        if (prefix.equals("\u001bE")) {
            resetPrinter();
        } else if (prefix.equals("\u001b&l")) {
            processPageControl(value, terminator);
        } else if (prefix.equals("\u001b*p")) {
            processPositioning(value, terminator);
        } else if (prefix.equals("\u001b(")) {
            processFontSelection(value, terminator);
        } else if (prefix.equals("\u001b)")) {
            processFontSelection(value, terminator);
        } else if (prefix.equals("\u001b*c")) {
            processPatternControl(value, terminator);
        } else if (prefix.equals("\u001b*r")) {
            processRasterGraphics(value, terminator);
        } else {
            logger.debug("Unhandled escape sequence: {}", command.getFullCommand());
        }
    }

    private void processControlCode(PCLCommand command) {
        char controlChar = command.getValue().charAt(0);
        
        switch (controlChar) {
            case '\f':
                formFeed();
                break;
            case '\r':
                carriageReturn();
                break;
            case '\n':
                lineFeed();
                break;
            case '\t':
                tab();
                break;
            default:
                logger.debug("Unhandled control code: {}", (int) controlChar);
        }
    }

    private void processPrintableData(PCLCommand command) {
        String text = command.getValue();
        if (currentPage == null) {
            createNewPage();
        }
        
        PCLDocument.PCLGraphicsElement textElement = new PCLDocument.PCLGraphicsElement(
            PCLDocument.PCLGraphicsElement.ElementType.TEXT,
            new Point2D.Double(graphicsState.getCurrentPosition().getX(), graphicsState.getCurrentPosition().getY()),
            text,
            graphicsState.getCurrentColor(),
            graphicsState.getCurrentFont()
        );
        
        currentPage.addElement(textElement);
        
        FontMetrics metrics = getFontMetrics(graphicsState.getCurrentFont());
        double newX = graphicsState.getCurrentPosition().getX() + metrics.stringWidth(text);
        graphicsState.setCurrentPosition(new Point2D.Double(newX, graphicsState.getCurrentPosition().getY()));
    }

    private void resetPrinter() {
        logger.debug("Reset printer");
        graphicsState = new PCLDocument.PCLGraphicsState();
        currentPage = null;
    }

    private void processPageControl(String value, char terminator) {
        try {
            int val = value.isEmpty() ? 0 : Integer.parseInt(value);
            
            switch (terminator) {
                case 'O':
                    setPageOrientation(val);
                    break;
                case 'A':
                    setPageSize(val);
                    break;
                case 'H':
                    setTopMargin(val);
                    break;
                default:
                    logger.debug("Unhandled page control: {}{}", value, terminator);
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid numeric value in page control: {}", value);
        }
    }

    private void processPositioning(String value, char terminator) {
        try {
            int val = value.isEmpty() ? 0 : Integer.parseInt(value);
            
            switch (terminator) {
                case 'X':
                    setHorizontalPosition(val);
                    break;
                case 'Y':
                    setVerticalPosition(val);
                    break;
                default:
                    logger.debug("Unhandled positioning: {}{}", value, terminator);
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid numeric value in positioning: {}", value);
        }
    }

    private void processFontSelection(String value, char terminator) {
        logger.debug("Font selection: {}{}", value, terminator);
    }

    private void processPatternControl(String value, char terminator) {
        logger.debug("Pattern control: {}{}", value, terminator);
    }

    private void processRasterGraphics(String value, char terminator) {
        logger.debug("Raster graphics: {}{}", value, terminator);
    }

    private void formFeed() {
        if (currentPage != null) {
            document.addPage(currentPage);
        }
        createNewPage();
    }

    private void carriageReturn() {
        Point2D current = graphicsState.getCurrentPosition();
        graphicsState.setCurrentPosition(new Point2D.Double(0, current.getY()));
    }

    private void lineFeed() {
        Point2D current = graphicsState.getCurrentPosition();
        Font font = graphicsState.getCurrentFont();
        FontMetrics metrics = getFontMetrics(font);
        double newY = current.getY() + metrics.getHeight();
        graphicsState.setCurrentPosition(new Point2D.Double(current.getX(), newY));
    }

    private void tab() {
        Point2D current = graphicsState.getCurrentPosition();
        double tabWidth = 40;
        double newX = Math.ceil(current.getX() / tabWidth) * tabWidth;
        graphicsState.setCurrentPosition(new Point2D.Double(newX, current.getY()));
    }

    private void setPageOrientation(int orientation) {
        graphicsState.setOrientation(orientation);
        logger.debug("Set page orientation: {}", orientation);
    }

    private void setPageSize(int size) {
        logger.debug("Set page size: {}", size);
    }

    private void setTopMargin(int margin) {
        logger.debug("Set top margin: {}", margin);
    }

    private void setHorizontalPosition(int position) {
        Point2D current = graphicsState.getCurrentPosition();
        graphicsState.setCurrentPosition(new Point2D.Double(position, current.getY()));
    }

    private void setVerticalPosition(int position) {
        Point2D current = graphicsState.getCurrentPosition();
        graphicsState.setCurrentPosition(new Point2D.Double(current.getX(), position));
    }

    private void createNewPage() {
        currentPage = new PCLDocument.PCLPage(new Dimension(612, 792));
        graphicsState.setCurrentPosition(new Point2D.Double(0, 0));
    }

    private FontMetrics getFontMetrics(Font font) {
        Canvas canvas = new Canvas();
        return canvas.getFontMetrics(font);
    }

    public PCLDocument getDocument() {
        return document;
    }
}