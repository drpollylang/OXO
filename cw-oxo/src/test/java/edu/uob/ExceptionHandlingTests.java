package edu.uob;

import static org.junit.jupiter.api.Assertions.assertThrows;
import edu.uob.OXOMoveException.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ExceptionHandlingTests {
    private OXOModel model;
    private OXOController controller;

    // Make a new "standard" (3x3) board before running each test case (i.e. this method runs before every `@Test` method)
    // In order to test boards of different sizes, winning thresholds or number of players, create a separate test file (without this method in it !)
    @BeforeEach
    void setup() {
        model = new OXOModel(3, 3, 3);
        model.addPlayer(new OXOPlayer('X'));
        model.addPlayer(new OXOPlayer('O'));
        controller = new OXOController(model);
    }

    @Test
    void testInvalidIdentifierLengthException() {
        assertThrows(InvalidIdentifierLengthException.class, ()-> controller.handleIncomingCommand("aa1"));
        assertThrows(InvalidIdentifierLengthException.class, ()-> controller.handleIncomingCommand(""));
        assertThrows(InvalidIdentifierLengthException.class, ()-> controller.handleIncomingCommand("a"));
        assertThrows(InvalidIdentifierLengthException.class, ()-> controller.handleIncomingCommand("1"));
        assertThrows(InvalidIdentifierLengthException.class, ()-> controller.handleIncomingCommand("aa11"));
    }

    @Test
    void testInvalidIdentifierCharacterException() {
        assertThrows(InvalidIdentifierCharacterException.class, ()-> controller.handleIncomingCommand("aa"));
        assertThrows(InvalidIdentifierCharacterException.class, ()-> controller.handleIncomingCommand("11"));
        assertThrows(InvalidIdentifierCharacterException.class, ()-> controller.handleIncomingCommand("1a"));
        assertThrows(InvalidIdentifierCharacterException.class, ()-> controller.handleIncomingCommand("*1"));
        assertThrows(InvalidIdentifierCharacterException.class, ()-> controller.handleIncomingCommand("a?"));
    }

    @Test
    void testOutsideCellRangeException() {
        assertThrows(OutsideCellRangeException.class, ()-> controller.handleIncomingCommand("d1"));
        assertThrows(OutsideCellRangeException.class, ()-> controller.handleIncomingCommand("a5"));
        assertThrows(OutsideCellRangeException.class, ()-> controller.handleIncomingCommand("b0"));
        assertThrows(OutsideCellRangeException.class, ()-> controller.handleIncomingCommand("z9"));

    }

    @Test
    void testCellAlreadyTakenException() throws OXOMoveException {
        controller.handleIncomingCommand("b2");
        controller.handleIncomingCommand("a1");
        controller.handleIncomingCommand("c3");
        assertThrows(CellAlreadyTakenException.class, ()-> controller.handleIncomingCommand("b2"));
        assertThrows(CellAlreadyTakenException.class, ()-> controller.handleIncomingCommand("a1"));
        assertThrows(CellAlreadyTakenException.class, ()-> controller.handleIncomingCommand("c3"));
    }
}
