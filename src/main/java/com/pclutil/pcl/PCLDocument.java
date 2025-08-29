package com.pclutil.pcl;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class PCLDocument {
    private final List<PCLPage> pages;
    private PCLGraphicsState graphicsState;
    private PCLPage currentPage;
    
    public PCLDocument() {
        this.pages = new ArrayList<>();
        this.graphicsState = new PCLGraphicsState();
        this.currentPage = null;
    }

    public void addPage(PCLPage page) {
        pages.add(page);
    }

    public List<PCLPage> getPages() {
        return new ArrayList<>(pages);
    }

    public PCLGraphicsState getGraphicsState() {
        return graphicsState;
    }

    public void setGraphicsState(PCLGraphicsState graphicsState) {
        this.graphicsState = graphicsState;
    }

    public PCLPage getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(PCLPage currentPage) {
        this.currentPage = currentPage;
    }

    public static class PCLPage {
        private final List<PCLGraphicsElement> elements;
        private final Dimension size;
        private final String text;

        public PCLPage(Dimension size) {
            this.size = size;
            this.elements = new ArrayList<>();
            this.text = "";
        }

        public PCLPage(Dimension size, String text) {
            this.size = size;
            this.elements = new ArrayList<>();
            this.text = text;
        }

        public void addElement(PCLGraphicsElement element) {
            elements.add(element);
        }

        public List<PCLGraphicsElement> getElements() {
            return new ArrayList<>(elements);
        }

        public Dimension getSize() {
            return size;
        }

        public String getText() {
            return text;
        }
    }

    public static class PCLGraphicsElement {
        private final ElementType type;
        private final Point2D position;
        private final String data;
        private final Color color;
        private final Font font;

        public enum ElementType {
            TEXT, LINE, RECTANGLE, CIRCLE, IMAGE
        }

        public PCLGraphicsElement(ElementType type, Point2D position, String data) {
            this(type, position, data, Color.BLACK, null);
        }

        public PCLGraphicsElement(ElementType type, Point2D position, String data, Color color, Font font) {
            this.type = type;
            this.position = position;
            this.data = data;
            this.color = color;
            this.font = font;
        }

        public ElementType getType() {
            return type;
        }

        public Point2D getPosition() {
            return position;
        }

        public String getData() {
            return data;
        }

        public Color getColor() {
            return color;
        }

        public Font getFont() {
            return font;
        }
    }

    public static class PCLGraphicsState {
        private Point2D currentPosition;
        private Font currentFont;
        private Color currentColor;
        private float lineWidth;
        private int orientation;

        public PCLGraphicsState() {
            this.currentPosition = new Point2D.Double(0, 0);
            this.currentFont = new Font("Courier", Font.PLAIN, 12);
            this.currentColor = Color.BLACK;
            this.lineWidth = 1.0f;
            this.orientation = 0;
        }

        public Point2D getCurrentPosition() {
            return currentPosition;
        }

        public void setCurrentPosition(Point2D currentPosition) {
            this.currentPosition = currentPosition;
        }

        public Font getCurrentFont() {
            return currentFont;
        }

        public void setCurrentFont(Font currentFont) {
            this.currentFont = currentFont;
        }

        public Color getCurrentColor() {
            return currentColor;
        }

        public void setCurrentColor(Color currentColor) {
            this.currentColor = currentColor;
        }

        public float getLineWidth() {
            return lineWidth;
        }

        public void setLineWidth(float lineWidth) {
            this.lineWidth = lineWidth;
        }

        public int getOrientation() {
            return orientation;
        }

        public void setOrientation(int orientation) {
            this.orientation = orientation;
        }
    }
}