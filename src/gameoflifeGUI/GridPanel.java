package gameoflifeGUI;
import pattern.*;

import javax.swing.*;

import gameoflife.Cellule;
import gameoflife.Grid;
import gameoflife.Position;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * This class Displays the grid of cells and handles rendering.
 * Draw the grid and cells (alive/dead).
 * Handle mouse events ( clicking to toggle cell states).
 * Update the grid based on the game logic and user interaction.
 */

public class GridPanel extends JPanel implements GridChangeListener {
    
    private int columns = 20;
    private int rows = 20;
    private static final double CELL_SIZE_SCALE = 2.5;
    private boolean[][] cellStates;
    private double scaleFactor = 1.0;
    private Point zoomCenter = new Point(0, 0);
    private boolean isDragging = false;
    private Point dragStart = null;
    
    /**
     * Constructeur de la grille.
     * Initialise la grille avec les paramètres par défaut et configure les listeners.
     */

    public GridPanel() {
        cellStates = new boolean[rows][columns];
        setBackground(new Color(0x1E1E1E));

        // Add mouse listeners for zooming, clicking, and dragging
        addMouseWheelListener(this::handleZoom);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                isDragging = true;
                dragStart = getCellCoordinates(e);
                handleCellClick(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isDragging = false;
                dragStart = null;
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    handleDoubleClick(e);
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (isDragging && dragStart != null) {
                    Point dragEnd = getCellCoordinates(e);
                    selectCellsBetween(dragStart, dragEnd);
                    dragStart = dragEnd;
                    repaint();
                }
            }
        });
    }

    /**
     * Définit la taille de la grille.
     * 
     * @param rows Le nombre de lignes de la grille
     * @param cols Le nombre de colonnes de la grille
     */
    public void setGridSize(int rows, int cols) {
        this.rows = rows;
        this.columns = cols;
        this.cellStates = new boolean[rows][columns];
        repaint();
    }

    /**
     * Applique un motif prédéfini à la grille.
     * 
     * @param pattern Le nom du motif à appliquer
     */
    public void applyPattern(String pattern) {
     
        try {
          
            Pattern.initializeGrid(this, pattern);
            notifyGridChanged();
        
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to load pattern: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
       }
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(zoomCenter.x, zoomCenter.y);
        g2d.scale(scaleFactor, scaleFactor);
        g2d.translate(-zoomCenter.x, -zoomCenter.y);

        int cellSize = (int) (Math.min(getWidth() / columns, getHeight() / rows) * CELL_SIZE_SCALE);
        int offsetX = (getWidth() - columns* cellSize) / 2;
        int offsetY = (getHeight() - rows * cellSize) / 2;

        for (int row = 0; row <rows; row++) {
            for (int col = 0; col < columns; col++) {
                g2d.setColor(cellStates[row][col] ? new Color(0x4CAF50) : new Color(0x2C2C2C));
                g2d.fillRect(offsetX + col * cellSize, offsetY + row * cellSize, cellSize, cellSize);
                g2d.setColor(new Color(0x333333));
                g2d.drawRect(offsetX + col * cellSize, offsetY + row * cellSize, cellSize, cellSize);
            }
        }
    }

    /**
     * Gère le zoom de la grille via la molette de la souris.
     * 
     * @param e L'événement de molette de souris
     */
    private void handleZoom(MouseWheelEvent e) {
        int notches = e.getWheelRotation();
        double zoomFactor = (notches < 0) ? 1.1 : 0.9;

        zoomCenter = e.getPoint();
        scaleFactor *= zoomFactor;
        scaleFactor = Math.max(0.4, Math.min(2.0, scaleFactor));

        revalidate();
        repaint();
    }
    
    private List<GridChangeListener> listeners = new ArrayList<>();
    private boolean syncing = false;
    
    /**
     * Ajoute un écouteur de changement de grille.
     * 
     * @param listener L'écouteur à ajouter
     */
    public void addGridChangeListener(GridChangeListener listener) {
        listeners.add(listener);
    }

    /**
     * Supprime un écouteur de changement de grille.
     * 
     * @param listener L'écouteur à supprimer
     */
    public void removeGridChangeListener(GridChangeListener listener) {
        listeners.remove(listener);
    }

    /**
     * Notifie tous les écouteurs d'un changement dans la grille.
     */
    private void notifyGridChanged() {
        if (!syncing) {
            boolean[][] currentState = getGridState();
            for (GridChangeListener listener : listeners) {
                listener.gridChanged(currentState);
            }
        }
    }

    /**
     * Vérifie si la grille est en mode synchronisation.
     * 
     * @return true si la grille est en synchronisation, false sinon
     */
    public boolean isSyncing() {
        return syncing;
    }

    /**
     * Définit le mode de synchronisation de la grille.
     * 
     * @param syncing true pour activer la synchronisation, false pour la désactiver
     */
    public void setSyncing(boolean syncing) {
        this.syncing = syncing;
    }

    /**
     * Gère le clic sur une cellule pour changer son état.
     * 
     * @param e L'événement de souris
     */
    private void handleCellClick(MouseEvent e) {
        Point cell = getCellCoordinates(e);
        if (cell != null) {
            cellStates[cell.y][cell.x] = !cellStates[cell.y][cell.x];
            notifyGridChanged();
            repaint();
        }
    }

    /**
     * Gère le double-clic pour réinitialiser le zoom.
     * 
     * @param e L'événement de souris
     */

    private void handleDoubleClick(MouseEvent e) {
        zoomCenter = e.getPoint();
        revalidate();
        repaint();
    }

    /**
     * Convertit les coordonnées de la souris en coordonnées de cellule.
     * 
     * @param e L'événement de souris
     * @return Les coordonnées de la cellule ou null si hors grille
     */
    private Point getCellCoordinates(MouseEvent e) {
        int x = (int) ((e.getX() - zoomCenter.x) / scaleFactor + zoomCenter.x);
        int y = (int) ((e.getY() - zoomCenter.y) / scaleFactor + zoomCenter.y);

        int cellSize = (int) (Math.min(getWidth() / columns, getHeight() / rows) * CELL_SIZE_SCALE);
        int offsetX = (getWidth() - columns * cellSize) / 2;
        int offsetY = (getHeight() - rows* cellSize) / 2;

        int col = (x - offsetX) / cellSize;
        int row = (y - offsetY) / cellSize;

        if (row >= 0 && row < rows && col >= 0 && col < columns) {
            return new Point(col, row);
        }
        return null;
    }

    /**
     * Sélectionne les cellules entre deux points.
     * 
     * @param start Le point de départ
     * @param end Le point d'arrivée
     */
    private void selectCellsBetween(Point start, Point end) {
        int x0 = start.x;
        int y0 = start.y;
        int x1 = end.x;
        int y1 = end.y;

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            if (x0 >= 0 && x0 < columns && y0 >= 0 && y0 < rows) {
                cellStates[y0][x0] = true;
            }

            if (x0 == x1 && y0 == y1) {
                break;
            }

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
        notifyGridChanged();
        repaint();
    }

    /**
     * Met à jour la grille avec de nouveaux états de cellules.
     * 
     * @param cellStates Tableau 2D des nouveaux états des cellules
     */
    public void updateGrid(boolean[][] cellStates) {
        this.cellStates = cellStates;
        System.out.println("updating grid \n");
        repaint();
    }

    /**
     * Réinitialise la grille en mettant toutes les cellules à l'état mort.
     */
    public void clearGrid() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                cellStates[row][col] = false;
            }
        }

        repaint();
    }

     /**
     * Retourne le nombre de lignes de la grille.
     * 
     * @return Le nombre de lignes
     */
    public int getRows() {
        return rows;
    }

    /**
     * Retourne le nombre de colonnes de la grille.
     * 
     * @return Le nombre de colonnes
     */
    public int getColumns() {
        return columns;
    }

    /**
     * Retourne l'état actuel de la grille.
     * 
     * @return Un tableau 2D représentant les états des cellules
     */
    public boolean[][] getGridState() {
        return cellStates;
    }

    /**
     * Met à jour la grille à partir d'un objet Grid.
     * 
     * @param grid L'objet Grid contenant les nouveaux états
     */
    public void updateGrid(Grid grid) {
    // Convert Grid object to boolean[][]
    boolean[][] newStates = new boolean[rows][columns];
    for (int i = 0; i < rows; i++) {
        for (int j = 0; j < columns; j++) {
            Position pos = new Position(i, j);
            Cellule cell = grid.getCellules().get(pos);
            newStates[i][j] = (cell != null && cell.isAlive());
        }
    }
    this.cellStates = newStates;
    repaint();
    }


    @Override
    public void gridChanged(boolean[][] newState) {
        throw new UnsupportedOperationException("Unimplemented method 'gridChanged'");
    }
}
