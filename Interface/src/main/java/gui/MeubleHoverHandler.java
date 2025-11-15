package gui;

import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import Controleur.Controleur;
import Domaine.ElementMobile;
import Domaine.SalleDeBain;
import DomaineDTO.MeubleDTO;
import DomaineDTO.SalleDeBainDTO;
import Inputs.Zoom;

public class MeubleHoverHandler extends MouseMotionAdapter {

    private GridPanel gridPanel;
    private Controleur salleDeBainCtrl;
    private Zoom zoom;
    private MeubleDTO meubleSurvoler;
    private SalleDeBainDTO salle;

    public MeubleHoverHandler(Controleur controleur, Zoom zoom, GridPanel gridPanel) {
        this.salleDeBainCtrl=controleur;
        this.salle = salleDeBainCtrl.getSalleDeBain();
        this.zoom = zoom;
        this.gridPanel = gridPanel;
    }

    public void mouseMoved(MouseEvent e) {
        MeubleDTO elementHovered = getElementHovered(e);

        if (elementHovered != meubleSurvoler) {
            meubleSurvoler = elementHovered;
            gridPanel.setMeubleHover(meubleSurvoler);
            gridPanel.repaint();
        }
    }

    private MeubleDTO getElementHovered(MouseEvent e) {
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

    private boolean survolMeuble(int cellX, int cellY, MeubleDTO m) {
        int x = m.getPositionMeubleDTO_X();
        int y = m.getPositionMeubleDTO_Y();
        int w = m.getWidthDTO();
        int l = m.getLengthDTO();

        return cellX >= x && cellX < x + w && cellY >= y && cellY < y + l;
    }

    public void resetHover() {
        if (meubleSurvoler != null) {
            meubleSurvoler = null;
            gridPanel.setMeubleHover(null);
            gridPanel.repaint();
        }
    }

    public MeubleDTO getMeubleHovered() {
        return meubleSurvoler;
    }
}
