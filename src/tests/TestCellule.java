package tests;

import gameoflife.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestCellule {

    @Test
    public void testConstructor() {
        Cellule cellule = new Cellule(new Position(0, 1), false);
        assertEquals("La position x de la cellule doit correspondre à getRow de cellule", 0, cellule.getPosition().getRow());
        assertEquals("La position y de la cellule doit correspondre à getCol de cellule", 1, cellule.getPosition().getCol());
        assertFalse("L'état de la cellule doit être initialisé à false", cellule.isAlive());
    }
}