package com.pclutil.pcl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

class PCLParserTest {

    private PCLParser parser;

    @BeforeEach
    void setUp() {
        // Setup will be done in each test method with specific input
    }

    @Test
    void testParseSimpleText() throws IOException {
        String input = "Hello World";
        parser = new PCLParser(new ByteArrayInputStream(input.getBytes()));
        
        List<PCLCommand> commands = parser.parseAll();
        
        assertEquals(1, commands.size());
        PCLCommand command = commands.get(0);
        assertEquals(PCLCommand.CommandType.PRINTABLE_DATA, command.getType());
        assertEquals("Hello World", command.getValue());
    }

    @Test
    void testParseEscapeSequence() throws IOException {
        String input = "\u001bE";  // Reset command
        parser = new PCLParser(new ByteArrayInputStream(input.getBytes()));
        
        List<PCLCommand> commands = parser.parseAll();
        
        assertEquals(1, commands.size());
        PCLCommand command = commands.get(0);
        assertEquals(PCLCommand.CommandType.ESCAPE_SEQUENCE, command.getType());
        assertEquals("\u001bE", command.getPrefix());
    }

    @Test
    void testParseControlCode() throws IOException {
        String input = "\f";  // Form feed
        parser = new PCLParser(new ByteArrayInputStream(input.getBytes()));
        
        List<PCLCommand> commands = parser.parseAll();
        
        assertEquals(1, commands.size());
        PCLCommand command = commands.get(0);
        assertEquals(PCLCommand.CommandType.CONTROL_CODE, command.getType());
        assertEquals("\f", command.getValue());
    }

    @Test
    void testParseComplexDocument() throws IOException {
        String input = "\u001bE\u001b&l0O\u001b*p100X\u001b*p200YHello\fWorld";
        parser = new PCLParser(new ByteArrayInputStream(input.getBytes()));
        
        List<PCLCommand> commands = parser.parseAll();
        
        assertTrue(commands.size() > 1);
        
        // First command should be reset
        PCLCommand resetCmd = commands.get(0);
        assertEquals(PCLCommand.CommandType.ESCAPE_SEQUENCE, resetCmd.getType());
    }

    @Test
    void testParsePositioningCommands() throws IOException {
        String input = "\u001b*p100X\u001b*p200Y";
        parser = new PCLParser(new ByteArrayInputStream(input.getBytes()));
        
        List<PCLCommand> commands = parser.parseAll();
        
        assertEquals(2, commands.size());
        
        PCLCommand xCmd = commands.get(0);
        assertEquals(PCLCommand.CommandType.ESCAPE_SEQUENCE, xCmd.getType());
        assertTrue(xCmd.getFullCommand().contains("X"));
        
        PCLCommand yCmd = commands.get(1);
        assertEquals(PCLCommand.CommandType.ESCAPE_SEQUENCE, yCmd.getType());
        assertTrue(yCmd.getFullCommand().contains("Y"));
    }

    @Test
    void testEmptyInput() throws IOException {
        String input = "";
        parser = new PCLParser(new ByteArrayInputStream(input.getBytes()));
        
        List<PCLCommand> commands = parser.parseAll();
        
        assertEquals(0, commands.size());
    }

    @Test
    void testMixedContent() throws IOException {
        String input = "Text\u001bE\r\nMore text\f";
        parser = new PCLParser(new ByteArrayInputStream(input.getBytes()));
        
        List<PCLCommand> commands = parser.parseAll();
        
        assertTrue(commands.size() >= 4);
        
        // Should have text, escape sequence, control codes, and more text
        boolean hasText = false;
        boolean hasEscape = false;
        boolean hasControl = false;
        
        for (PCLCommand cmd : commands) {
            if (cmd.getType() == PCLCommand.CommandType.PRINTABLE_DATA) hasText = true;
            if (cmd.getType() == PCLCommand.CommandType.ESCAPE_SEQUENCE) hasEscape = true;
            if (cmd.getType() == PCLCommand.CommandType.CONTROL_CODE) hasControl = true;
        }
        
        assertTrue(hasText);
        assertTrue(hasEscape);
        assertTrue(hasControl);
    }
}