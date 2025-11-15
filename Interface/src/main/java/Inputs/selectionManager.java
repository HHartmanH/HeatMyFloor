package Inputs;

import Controleur.Controleur;
import Domaine.SalleDeBain;
import DomaineDTO.MeubleDTO;
import DomaineDTO.SalleDeBainDTO;
import gui.GridPanel;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class selectionManager implements MouseListener {
    private SalleDeBainDTO salle;
    private Zoom zoom;
    private MeubleDTO meubleDTO;
    private GridPanel gridPanel;
    private Controleur salleDeBainCtrl;

    /**
     * Constructeur de la classe selectionManager
     * @param salle Instance de SalleDeBainDTO
     * @param controleur Instance de Controleur
     * @param zoom Instance de Zoom
     * @param gridPanel Instance de GridPanel
     */
    public selectionManager(SalleDeBainDTO salle ,Controleur controleur, Zoom zoom, GridPanel gridPanel) {
        this.salleDeBainCtrl=controleur;
        this.salle = controleur.getSalleDeBain();
        this.zoom = zoom;
        this.gridPanel = gridPanel;
    }

    /**
     * @brief S'assure d'aller chercher, dans la liste de meuble, le meuble sous la sourie.
     * @param e L'événement qui doit être vérifié.
     * @return retourne une instance de MeubleDTO.
     */
    public MeubleDTO getElementSelected(MouseEvent e) {
        double worldX = (e.getX() - zoom.getTranslateX()) / zoom.getZoom();
        double worldY = (e.getY() - zoom.getTranslateY()) / zoom.getZoom();
        int cellX = (int)(worldX / gridPanel.getCellsize());
        int cellYFromTop = (int)(worldY / gridPanel.getCellsize());
        int cellY = salle.getLength() - 1 - cellYFromTop;

        for (MeubleDTO m : salleDeBainCtrl.getListeMeubleDTO()) {
            if (survolMeuble(cellX, cellY, m) ) {
                return m;
            }
        }
        return null;
    }

    /**
     * @brief Caractéristique du meuble survoler par la souris, vérifie que c'est bien un meuble
     * @param cellX
     * @param cellY
     * @param m
     * @return Un boolean qui vérifie bien l'existence de ce meuble.
     */
    private boolean survolMeuble(int cellX, int cellY, MeubleDTO m) {
        int x = m.getPositionMeubleDTO_X();
        int y = m.getPositionMeubleDTO_Y();
        int w = m.getWidthDTO();
        int l = m.getLengthDTO();

        return cellX >= x && cellX < x + w && cellY >= y && cellY < y + l;
    }

    /**
     * @brief Override de la méthode mouseClicked afin que lorsqu'on appuie sur le meuble en question
     * dans une liste des meubles de la salle de bain, on va le meuble dans la liste.
     * @param e L'événement qui doit être vérifié.
     */
    @Override
    public void mouseClicked(MouseEvent e) {
        meubleDTO = getElementSelected(e);

        for (MeubleDTO meuble : salleDeBainCtrl.getListeMeubleDTO()) {
            meuble.setSelectionne(false);
        }

        if (meubleDTO != null) {
            meubleDTO.setSelectionne(true);

            //ChatGpt
            //Test pour vérifier la selection de l'objet
            System.out.println("Meuble sélectionné : "
                    + meubleDTO.getIdDTO()
                    + " | X=" + meubleDTO.getPositionMeubleDTO_X()
                    + " | Y=" + meubleDTO.getPositionMeubleDTO_Y()
                    + " | W=" + meubleDTO.getWidthDTO()
                    + " | H=" + meubleDTO.getLengthDTO()
            );
        } else {
            System.out.println("Aucun meuble sélectionné.");
        }
        //Fin test par Chat GPT



        gridPanel.repaint();
    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}
