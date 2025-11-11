//package gui;
//
//import java.awt.event.MouseEvent;
//import java.awt.event.MouseMotionAdapter;
//
//import Domaine.ElementMobile;
//import Domaine.SalleDeBain;
//import Inputs.Zoom;
//
//public class MeubleHoverHandler extends MouseMotionAdapter {
//
//    private GridPanel gridPanel;
//    private SalleDeBain salle;
//    private Zoom zoom;
//    private ElementMobile meubleSurvoler;
//
//    public MeubleHoverHandler(SalleDeBain salle, Zoom zoom, GridPanel gridPanel) {
//        this.salle = salle;
//        this.zoom = zoom;
//        this.gridPanel = gridPanel;
//    }
//
//    public void mouseMoved(MouseEvent e) {
//        ElementMobile elementHovered = getElementHovered(e);
//
//        if (elementHovered != meubleSurvoler) {
//            meubleSurvoler = elementHovered;
//            gridPanel.setMeubleHover(meubleSurvoler);
//            gridPanel.repaint();
//        }
//    }
//
//    private ElementMobile getElementHovered(MouseEvent e) {
//        double worldX = (e.getX() - zoom.getTranslateX()) / zoom.getZoom();
//        double worldY = (e.getY() - zoom.getTranslateY()) / zoom.getZoom();
//        int cellX = (int)(worldX / gridPanel.getCellsize());
//        int cellYFromTop = (int)(worldY / gridPanel.getCellsize());
//        int cellY = salle.getLength() - 1 - cellYFromTop;
//
//        for (ElementMobile m : salle.getMeubles()) {
//            if (survolMeuble(cellX, cellY, m) ) {
//                return m;
//            }
//        }
//        return null;
//
//    }
//
//    private boolean survolMeuble(int cellX, int cellY, ElementMobile m) {
//        int x = m.getPosition().getPositionX();
//        int y = m.getPosition().getPositionY();
//        int w = m.getWidth();
//        int l = m.getLength();
//
//        return cellX >= x && cellX < x + w && cellY >= y && cellY < y + l;
//    }
//
//    public void resetHover() {
//        if (meubleSurvoler != null) {
//            meubleSurvoler = null;
//            gridPanel.setMeubleHover(null);
//            gridPanel.repaint();
//        }
//    }
//
//    public ElementMobile getMeubleHovered() {
//        return meubleSurvoler;
//    }
//}
