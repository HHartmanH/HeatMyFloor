package Inputs;

import Controleur.Controleur;
import DomaineDTO.DrainDTO;
import DomaineDTO.MeubleDTO;
import DomaineDTO.SalleDeBainDTO;
import gui.GridPanel;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class selectionManager implements MouseListener{
    private SalleDeBainDTO salle;
    private Zoom zoom;
    private MeubleDTO meubleDTO;
    private DrainDTO drainDTO;
    private GridPanel gridPanel;
    private Controleur salleDeBainCtrl;


    private MeubleDTO meubleSelectionne;
    private DrainDTO drainSelectionne;



    /**
     * @brief Constructeur de la classe selectionManager
     * @param controleur Instance de Controleur
     * @param zoom       Instance de Zoom
     * @param gridPanel  Instance de GridPanel
     */
    public selectionManager(Controleur controleur, Zoom zoom, GridPanel gridPanel) {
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
        int cellY = salleDeBainCtrl.getSalleDeBain().getLength() - 1 - cellYFromTop;

        for (MeubleDTO m : salleDeBainCtrl.getListeMeubleDTO()) {
            if (survolMeuble(cellX, cellY, m) ) {
                return m;
            }
        }
        return null;
    }

    /**
     * S'assure d'aller chercher, dans la liste de drain, le drain sous la sourie
     * @param e L'événement qui doit être vérifié.
     * @return retourne une instance de DrainDTO
     */
    public DrainDTO getElementDrain(MouseEvent e) {
        double worldX = (e.getX() - zoom.getTranslateX()) / zoom.getZoom();
        double worldY = (e.getY() - zoom.getTranslateY()) / zoom.getZoom();
        int cellX = (int)(worldX / gridPanel.getCellsize());
        int cellYFromTop = (int)(worldY / gridPanel.getCellsize());
        int cellY = salleDeBainCtrl.getSalleDeBain().getLength() - 1 - cellYFromTop;

        for (DrainDTO d : salleDeBainCtrl.getListeDrainDTO()) {
            if (survolDrain(cellX, cellY, d)) {
                return d;
            }
        }
        return null;
    }

    /**
     * @brief Caractéristique du meuble survolé par la souris, vérifie que c'est bien un meuble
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
     * Caractéristiques du drain survolé par la souris, vérifie que c'est bien un drain
     * @param cellX
     * @param cellY
     * @param d
     * @return
     */
    private boolean survolDrain(int cellX, int cellY, DrainDTO d) {
        int x = d.getPositionDrainDTOX();
        int y = d.getPositionDrainDTOY();
        int diametre = d.getDiametreDTO();

        return cellX >= x && cellX < x + diametre && cellY >= y && cellY < y + diametre;
    }

    /**
     * @brief Override de la méthode mouseClicked afin que lorsqu'on appuie sur le meuble ou le drain en question
     * dans une liste des meubles ou de drain de la salle de bain, on a le meuble ou le drain dans la liste.
     * @param e L'événement qui doit être vérifié.
     */
    @Override
    public void mouseClicked(MouseEvent e) {
        meubleDTO  = getElementSelected(e);
        drainDTO =  getElementDrain(e);

        for (MeubleDTO meuble : salleDeBainCtrl.getListeMeubleDTO()) {
            meuble.setSelectionne(false);
        }

        for (DrainDTO d : salleDeBainCtrl.getListeDrainDTO()) {
            d.setSelectionne(false);
        }

        meubleSelectionne = null;
        drainSelectionne = null;

        //On va chercher le drain
        //DrainDTO drainDTO = getElementDrain(e);
        //On va chercher le meuble
        //MeubleDTO meuble = getElementSelected(e);

        if (drainDTO != null) {
            drainDTO.setSelectionne(true);
            drainSelectionne = drainDTO;
            meubleDTO = null;

            //Test par chatGPT
            System.out.println("Drain sélectionné : "
                    + drainDTO.getIdDTO()
                    + " | X=" + drainDTO.getPositionDrainDTOX()
                    + " | Y=" + drainDTO.getPositionDrainDTOY()
                    + " | D=" + drainDTO.getDiametreDTO()
            );
            //Fin test

            gridPanel.setDrainSelectionne(drainSelectionne);
            gridPanel.setMeubleSelectionne(null);
            gridPanel.repaint();
            return;
        }
        else if (meubleDTO != null) {
            meubleDTO.setSelectionne(true);
            meubleSelectionne = meubleDTO;

            //Test ChatGPT
            System.out.println("Meuble sélectionné : "
                    + meubleDTO.getIdDTO()
                    + " | X=" + meubleDTO.getPositionMeubleDTO_X()
                    + " | Y=" + meubleDTO.getPositionMeubleDTO_Y()
                    + " | W=" + meubleDTO.getWidthDTO()
                    + " | L=" + meubleDTO.getLengthDTO()
            );
            //fin Test

            gridPanel.setMeubleSelectionne(meubleSelectionne);
            gridPanel.setDrainSelectionne(null);
            gridPanel.repaint();
            return;
        }

        gridPanel.repaint();
    }

    /**
     * @brief Va chercher l'état de la variables drainSelectionne
     * @return Renvoie l'instance de DrainDTO selectionne
     */
    public DrainDTO getDrainSelectionne(){
        return drainSelectionne;
    }

    /**
     * @brief Va chercher l'état de la variables meubleSlectionne
     * @return Renvoie l'instance de MeublesDTO selectionne
     */
    public MeubleDTO getMeubleSelectionne(){
        return meubleSelectionne;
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
