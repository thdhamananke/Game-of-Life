package hashlife;

import java.util.HashMap;
import java.util.Objects;

public class QuadTreeNode {
    private static final QuadTreeNode[] EMPTY_NODES = new QuadTreeNode[32];
    private static final HashMap<QuadTreeNode, QuadTreeNode> NODE_CACHE = new HashMap<>();
    
    private final int size;
    private final int level;
    private final int population;
    private final int state;
    private final QuadTreeNode southWest;
    private final QuadTreeNode southEast;
    private final QuadTreeNode northEast;
    private final QuadTreeNode northWest;

    static {
        EMPTY_NODES[0] = new QuadTreeNode(0);
        for (int level = 1; level < EMPTY_NODES.length; level++) {
            EMPTY_NODES[level] = new QuadTreeNode(
                EMPTY_NODES[level-1], EMPTY_NODES[level-1], 
                EMPTY_NODES[level-1], EMPTY_NODES[level-1]);
        }
    }

    /**
     * Constructeur pour créer un nœud feuille avec un état donné (0 ou 1).
     *
     * @param state l'état du nœud : 0 pour mort, 1 pour vivant.
    */
    public QuadTreeNode(int state) {
        this.state = state;
        this.level = 0;
        this.size = 1;
        this.population = state;
        this.northWest = null;
        this.northEast = null;
        this.southWest = null;
        this.southEast = null;
    }

    /**
     * Constructeur pour créer un nœud interne composé de quatre sous-nœuds.
     *
     * @param nw le quadrant nord-ouest
     * @param ne le quadrant nord-est
     * @param sw le quadrant sud-ouest
     * @param se le quadrant sud-est
     * @throws NullPointerException si l'un des sous-nœuds est null
    */
    public QuadTreeNode(QuadTreeNode nw, QuadTreeNode ne, QuadTreeNode sw, QuadTreeNode se) {
        this.northWest = Objects.requireNonNull(nw, "northWest cannot be null");
        this.northEast = Objects.requireNonNull(ne, "northEast cannot be null");
        this.southWest = Objects.requireNonNull(sw, "southWest cannot be null");
        this.southEast = Objects.requireNonNull(se, "southEast cannot be null");
        this.level = nw.level + 1;
        this.size = nw.size * 2;
        this.population = nw.population + ne.population + sw.population + se.population;
        this.state = 0;
    }

    /**
     * Crée ou récupère un nœud feuille à partir de son état.
     * Utilise un cache pour éviter la duplication de nœuds identiques.
     *
     * @param state l'état du nœud : 0 (mort) ou 1 (vivant)
     * @return un nœud feuille avec l'état donné
     */
    public static QuadTreeNode create(int state) {
        QuadTreeNode leaf = new QuadTreeNode(state);
        QuadTreeNode cachedNode = NODE_CACHE.get(leaf);

        if (cachedNode == null) {
            NODE_CACHE.put(leaf, leaf);
            return leaf;
        } else {
            return cachedNode;
        }
    }

    /**
     * Crée ou récupère un nœud interne à partir de quatre sous-nœuds.
     * Si tous les sous-nœuds sont vides (population nulle), retourne un nœud vide de niveau supérieur.
     * Utilise un cache pour éviter la duplication de nœuds identiques.
     *
     * @param nw quadrant nord-ouest
     * @param ne quadrant nord-est
     * @param sw quadrant sud-ouest
     * @param se quadrant sud-est
     * @return un nœud composé ou un nœud vide si tous les quadrants sont vides
    */
    public static QuadTreeNode create(QuadTreeNode nw, QuadTreeNode ne, QuadTreeNode sw, QuadTreeNode se) {
        if (nw.population == 0 && ne.population == 0 && sw.population == 0 && se.population == 0) {
            return emptyNode(nw.level + 1);
        }

        QuadTreeNode node = new QuadTreeNode(nw, ne, sw, se);
        QuadTreeNode cachedNode = NODE_CACHE.get(node);

        if (cachedNode == null) {
            NODE_CACHE.put(node, node);
            return node;
        } else {
            return cachedNode;
        }
    }

    /**
     * Retourne un nœud vide (sans population) pour un niveau donné.
     * Si un nœud vide pour ce niveau existe déjà, il est retourné depuis un cache.
     * Sinon, il est généré récursivement à partir du dernier niveau connu.
     *
     * @param level le niveau du nœud souhaité
     * @return un nœud vide de niveau donné
    */
    public static QuadTreeNode emptyNode(int level) {
        if (level < 0) level = 0;
        if (level < EMPTY_NODES.length) return EMPTY_NODES[level];

        QuadTreeNode node = EMPTY_NODES[EMPTY_NODES.length - 1];
        for (int i = EMPTY_NODES.length; i <= level; i++) {
            node = create(node, node, node, node);
        }
        return node;
    }

    // Getters
    public QuadTreeNode getSW() { return southWest; }
    public QuadTreeNode getSE() { return southEast; }
    public QuadTreeNode getNE() { return northEast; }
    public QuadTreeNode getNW() { return northWest; }
    public int getSize() { return size; }
    public int getLevel() { return level; }
    public int getState() { return state; }
    public int getPopulation() { return population; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof QuadTreeNode)) return false;
        QuadTreeNode other = (QuadTreeNode) obj;
        
        if (level != other.level) return false;
        if (level == 0) return state == other.state;
        
        return northWest.equals(other.northWest) &&
               northEast.equals(other.northEast) &&
               southWest.equals(other.southWest) &&
               southEast.equals(other.southEast);
    }

    @Override
    public int hashCode() {
        if (level == 0) return Objects.hash(level, state);
        return Objects.hash(level, northWest, northEast, southWest, southEast);
    }

    @Override
    public String toString() {
        if (level == 0) return String.valueOf(state);
        return String.format("[%s,%s,%s,%s]", northWest, northEast, southWest, southEast);
    }


    /**
     * Ajoute une bordure de nœuds vides autour du nœud actuel et renvoie le nouveau nœud racine
     *
     * @return le nouveau nœud racine avec une bordure de nœuds vides ajoutée autour du nœud actuel
    */
    public QuadTreeNode addBorder() {
        if (this.getLevel() == 0) {
            QuadTreeNode empty = emptyNode(0); // niveau 0 vide
            // Créer un nouveau niveau 1 où seul SE contient le nœud courant
            return new QuadTreeNode(
                new QuadTreeNode(empty, empty, empty, empty),
                new QuadTreeNode(empty, empty, empty, empty),
                new QuadTreeNode(empty, empty, empty, empty),
                new QuadTreeNode(empty, empty, empty, this)
            );
        }
    
        QuadTreeNode border = emptyNode(this.getLevel() - 1);
        return new QuadTreeNode(
            new QuadTreeNode(border, border, border, this.getNW()),
            new QuadTreeNode(border, border, this.getNE(), border),
            new QuadTreeNode(border, this.getSW(), border, border),
            new QuadTreeNode(this.getSE(), border, border, border)
        );
    }
    

    /**
     * @pre le QuadTreeNode actuel doit avoir un niveau supérieur ou égal à 2.
     * @post le nœud central du QuadTreeNode actuel est retourné.
     * @return le nœud central du QuadTreeNode actuel.
     * @throws IllegalStateException si level < 2 et le nœud n'est pas vide
     */
    public QuadTreeNode getCenter() {
        if (this.level < 2) {
            return QuadTreeNode.create(0); // Retourne toujours un nœud mort (0) pour level < 2
        }
        return QuadTreeNode.create(
            this.southWest.northEast,
            this.southEast.northWest,
            this.northWest.southEast,
            this.northEast.southWest
        );
    }

    public static void clearCache() {
        NODE_CACHE.clear();
    }
}