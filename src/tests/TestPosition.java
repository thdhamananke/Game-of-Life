package tests;

import static org.junit.Assert.assertEquals;
import org.junit.Test; // l'annotation @Test

import gameoflife.*;


public class TestPosition {
    
    @Test
    public void testConstructor() {
        Position position = new Position(4, 6);
        assertEquals("Le nombre de ligne doit etre identique à celui de position.getRow() ", 4, position.getRow());
        assertEquals("Le nombre de colones doit etre identique à celui de position.getCol() ", 6, position.getCol());
    }
}
