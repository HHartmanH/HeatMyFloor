package gui;

import Controleur.SalleDeBainControleur;
import javax.swing.*;
import java.awt.datatransfer.*;
import java.io.IOException;

public class DragController extends TransferHandler {

    private final SalleDeBainControleur controleur;
    private final GridPanel grid;

    public DragController(SalleDeBainControleur controleur, GridPanel grid) {
        this.controleur = controleur;
        this.grid = grid;
    }

    @Override
    public boolean canImport(TransferSupport support) {
        return support.isDataFlavorSupported(DataFlavor.stringFlavor);
    }

    @Override
    public boolean importData(TransferSupport support) {
        if (!canImport(support)) return false;

        try {
            String meubleName = (String) support.getTransferable()
                    .getTransferData(DataFlavor.stringFlavor);

            // Position de drop en pixels → cellule
            var dp = support.getDropLocation().getDropPoint();
            int cellSize = grid.getCellsize();
            int cellX = dp.x / cellSize;
            int cellYFromTop = dp.y / cellSize;
            int cellY = grid.getSalleLength() - 1 - cellYFromTop;


            int w = 3, l = 3;

            boolean ok = controleur.ajouterMeuble(meubleName, cellX, cellY, w, l);
            if (!ok) {
                JOptionPane.showMessageDialog(grid, "Placement impossible (zone occupée / hors pièce).");
            } else {
                grid.repaint();
            }
            return ok;
        } catch (UnsupportedFlavorException | IOException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}
