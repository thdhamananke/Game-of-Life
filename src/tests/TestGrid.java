package tests;

import gameoflife.*;
import neighborhood.*;
import java.util.*;

import org.junit.*;
import static org.junit.Assert.*;

public class TestGrid {
    private Grid grid;
    private Generator generator;

    @Before
    public void testConstructor() {
        generator = new Generator();
        grid = new Grid(5, 5, new MooreNeighborhood());
    }
    
    @Test
    public void testGridInitialization() {
        assertEquals(5, grid.getRows());
        assertEquals(5, grid.getCols());

        Map<Position, Cellule> cellules = grid.getCellules();
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                Position pos = new Position(i, j);
                assertNotNull(cellules.get(pos));  // Vérifie que la cellule existe
                assertFalse(cellules.get(pos).isAlive());  // Vérifie que la cellule est morte
            }
        }
    }
    
    @Test
    public void testSetCelluleState() {
        Position pos = new Position(2, 3);
        grid.setCelluleState(pos, true);
        assertTrue(grid.getCellules().get(pos).isAlive());
        
        grid.setCelluleState(pos, false);
        assertFalse(grid.getCellules().get(pos).isAlive());
    }
    
    @Test
    public void testSetNeighborhood() {
        Neighborhood moore = new MooreNeighborhood();
        Neighborhood vonNeumann = new VonNeumannNeighborhood();
        Neighborhood margolus = new MargolusNeighborhood();
        
        grid.setNeighborhood(moore);
        assertEquals(moore, grid.getNeighborhood());
        
        grid.setNeighborhood(vonNeumann);
        assertEquals(vonNeumann, grid.getNeighborhood());
        
        grid.setNeighborhood(margolus);
        assertEquals(margolus, grid.getNeighborhood());
    }

    @Test
    public void testGridNextGeneration() {
        grid.setCelluleState(new Position(1, 2), true);
        grid.setCelluleState(new Position(2, 2), true);
        grid.setCelluleState(new Position(3, 2), true);

        // État initial
        String before = grid.toString();
        grid = generator.nextGeneration(grid);

        // La grille doit avoir changé
        String after = grid.toString();
        assertNotEquals("La grille doit évoluer", before, after);
        assertTrue("Le compteur de génération doit être > 0", generator.getGeneratorCount() > 0);

        // Vérifiez l'état attendu
        assertTrue(grid.getCellules().get(new Position(2, 1)).isAlive());
        assertTrue(grid.getCellules().get(new Position(2, 2)).isAlive());
        assertTrue(grid.getCellules().get(new Position(2, 3)).isAlive());
        assertFalse(grid.getCellules().get(new Position(1, 2)).isAlive());
        assertFalse(grid.getCellules().get(new Position(3, 2)).isAlive());
    }

    @Test
    public void testNeighborhoodNotNull() {
        assertNotNull(grid.getNeighborhood());
    }

    @Test
    public void testIsValidPosition() {
        assertTrue(grid.isValidPosition(new Position(0, 0)));  // Coin supérieur gauche
        assertTrue(grid.isValidPosition(new Position(4, 4)));  // Coin inférieur droit
        assertFalse(grid.isValidPosition(new Position(-1, 0))); // Position invalide
        assertFalse(grid.isValidPosition(new Position(5, 5))); // Position invalide
    }

    @Test
    public void testGetValidNeighbors() {
        Position pos = new Position(2, 2);
        
        // Test avec MooreNeighborhood
        grid.setNeighborhood(new MooreNeighborhood());
        List<Cellule> mooreNeighbors = grid.getNeighborhood().getNeighbors(grid, pos);
        assertNotNull(mooreNeighbors);
        assertEquals(8, mooreNeighbors.size());
        
        // Test avec VonNeumannNeighborhood
        grid.setNeighborhood(new VonNeumannNeighborhood());
        List<Cellule> vonNeumannNeighbors = grid.getNeighborhood().getNeighbors(grid, pos);
        assertNotNull(vonNeumannNeighbors);
        assertEquals(4, vonNeumannNeighbors.size());
        
        // Test avec MargolusNeighborhood
        grid.setNeighborhood(new MargolusNeighborhood());
        List<Cellule> margolusNeighbors = grid.getNeighborhood().getNeighbors(grid, pos);
        assertNotNull(margolusNeighbors);
        assertTrue(margolusNeighbors.size() >= 2 && margolusNeighbors.size() <= 4);
    }

    @Test
    public void testIsAllDead() {
        assertTrue(grid.isAllDead());
        grid.setCelluleState(new Position(2, 2), true);
        assertFalse(grid.isAllDead()); // Une cellule vivante doit faire échouer la condition
    }
}
