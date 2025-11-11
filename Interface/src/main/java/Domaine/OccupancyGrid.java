
package Domaine;

/** Grille d'occupation distinguant le corps et la zone tampon (buffer). */
final class OccupancyGrid {
    private final int width, length;

    /** true = cellule occupée par le CORPS d’un meuble */
    private final boolean[][] occCore;
    /** true = cellule occupée uniquement par la ZONE TAMPON (pas le corps) */
    private final boolean[][] occBuffer;

    OccupancyGrid(int width, int length) {
        if (width <= 0 || length <= 0) throw new IllegalArgumentException("Dimensions invalides");
        this.width = width;
        this.length = length;
        this.occCore   = new boolean[width][length];
        this.occBuffer = new boolean[width][length];
    }

    int getWidth()  { return width; }
    int getLength() { return length; }

    /** Libre si ni corps ni buffer n’occupent la case. */
    boolean isFreeRect(int x, int y, int w, int l, int buffer) {
        int sx = Math.max(0, x - buffer);
        int sy = Math.max(0, y - buffer);
        int ex = Math.min(width,  x + w + buffer);
        int ey = Math.min(length, y + l + buffer);
        for (int i = sx; i < ex; i++) {
            for (int j = sy; j < ey; j++) {
                if (occCore[i][j] || occBuffer[i][j]) return false;
            }
        }
        return true;
    }

    /** Marque/démarque le CORPS + la ZONE TAMPON en les distinguant. */
    void markRect(int x, int y, int w, int l, boolean val, int buffer) {
        // corps
        for (int dx = 0; dx < w; dx++) {
            for (int dy = 0; dy < l; dy++) {
                occCore[x + dx][y + dy] = val;
                // si val=false, on enlève le corps ici; la zone tampon est gérée plus bas
            }
        }
        // tampon périphérique
        for (int i = x - buffer; i <= x + w + buffer - 1; i++) {
            for (int j = y - buffer; j <= y + l + buffer - 1; j++) {
                if (i >= 0 && i < width && j >= 0 && j < length) {
                    boolean dansCorps = (i >= x && i < x + w && j >= y && j < y + l);
                    if (!dansCorps) {
                        occBuffer[i][j] = val;
                    }
                }
            }
        }
    }

    /** Pour la couleur : */
    boolean isCoreCell(int x, int y)   { return occCore[x][y]; }
    boolean isBufferCell(int x, int y) { return !occCore[x][y] && occBuffer[x][y]; }
}
