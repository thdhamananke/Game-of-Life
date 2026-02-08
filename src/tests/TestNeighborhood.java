package tests;

import gameoflife.*;
import neighborhood.*;

import org.junit.*;
import static org.junit.Assert.*;
import java.util.*;

public class TestNeighborhood {
    private Grid grid;
    private Position position;

    @Before
    public void testConstructor() {
        position = new Position(2, 2);
        grid = new Grid(5, 5, new MooreNeighborhood());
        grid.getCellules().get(position).setAlive(true);  // On active la cellule centrale
    }

    @Test
    public void testMooreNeighborhood() {
        MooreNeighborhood neighborhood = new MooreNeighborhood();
        position = new Position(2, 2);
        List<Cellule> neighbors = neighborhood.getNeighbors(grid, position);
        assertEquals(8, neighbors.size());
    }

    @Test
    public void testVonNeumannNeighborhood() {
        VonNeumannNeighborhood neighborhood = new VonNeumannNeighborhood();
        position = new Position(2, 2);
        List<Cellule> neighbors = neighborhood.getNeighbors(grid, position);
        assertEquals(4, neighbors.size());
    }

    @Test
    public void testMargolusNeighborhood() {
        MargolusNeighborhood neighborhood = new MargolusNeighborhood();
        position = new Position(2, 2);
        List<Cellule> neighbors = neighborhood.getNeighbors(grid, position);
        assertEquals(4, neighbors.size());
    }

    @Test
    public void testCountAliveNeighborsComplexGrid() {
        Neighborhood[] neighborhoods = {
            new MooreNeighborhood(),
            new VonNeumannNeighborhood(),
            new MargolusNeighborhood()
        };
        
        // Activer plusieurs cellules autour de (2,2)
        grid.getCellules().get(new Position(1, 1)).setAlive(true);
        grid.getCellules().get(new Position(1, 2)).setAlive(true);
        grid.getCellules().get(new Position(1, 3)).setAlive(true);
        grid.getCellules().get(new Position(2, 1)).setAlive(true);
        grid.getCellules().get(new Position(2, 3)).setAlive(true);
        grid.getCellules().get(new Position(3, 1)).setAlive(true);
        grid.getCellules().get(new Position(3, 2)).setAlive(true);
        grid.getCellules().get(new Position(3, 3)).setAlive(true);
            
        for (Neighborhood neighborhood : neighborhoods) {
            position = new Position(2, 2);
            int aliveNeighbors = neighborhood.countAliveNeighbors(grid, position);

            System.out.println("Voisinage : " + neighborhood.getClass().getSimpleName() + ", Nombre de voisins vivants: " + aliveNeighbors);

            if (neighborhood instanceof MooreNeighborhood) {
                assertEquals(8, aliveNeighbors);
            } else if (neighborhood instanceof VonNeumannNeighborhood) {
                assertEquals(4, aliveNeighbors);
            } else if (neighborhood instanceof MargolusNeighborhood) {
                assertTrue(aliveNeighbors >= 2 && aliveNeighbors <= 4);
            }
        }
    }
}
