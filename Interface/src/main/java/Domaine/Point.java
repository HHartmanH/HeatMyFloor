package Domaine;

public class Point {

    private int positionX;
    private int positionY;

    /**
     * @brief Constructeur de la classe Point
     * @param positionX un entier qui représente la position sur l'axe des abscisses
     * @param positionY un entier qui représente la position sur l'axe des ordonnées
     */
    public Point(int positionX, int positionY) {
        this.positionX = positionX;
        this.positionY = positionY;
    }

    /**
     * @brief Permet d'acccéder à la position de l'élément mobile selon l'axe des abscisses
     * @return la position de l'élément mobile selon l'axe des abscisses
     */
    public int getPositionX() {
        return positionX;
    }

    /**
     * @brief Permet d'accéder à la position de l'élément mobile serlon l'axe des ordonées
     * @return La position de l'élément mobile selon l'axe des abscisses
     */
    public int getPositionY() {
        return positionY;
    }
}
