package Domaine;

public enum Meublier {
    PLACARD(3,3, false, false),
    ARMOIRE(3,3, false, false),
    DOUCHE(3,3, false, true),
    TOLETTE(3,3, false, true),
    BAIN(3,3, false, true),
    VANITE(3,3, false, true),
    SECHESERVIETTE(3,3, true, false),
    PLINTHE(3,3, true, false),
    CONVECTEUR(3,3,  true, false),
    CALORIFERE(3,3, true, false);

    private final int width;
    private final int height;
    private final boolean chauffant;
    private final boolean drain;

    Meublier(int width, int height, boolean chauffant, boolean drain) {
        this.width = width;
        this.height = height;
        this.chauffant = chauffant;
        this.drain = drain;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isChauffant() {
        return chauffant;
    }

    public boolean isDrain() {
        return drain;
    }
}
