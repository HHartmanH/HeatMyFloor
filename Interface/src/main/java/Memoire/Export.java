package Memoire;

import gui.GridPanel;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public final class Export {

    private Export(){};

    private static File dossierParDefaut = trouverDossierExport();

    private static File trouverDossierExport() {
        File dir = new File(System.getProperty("user.dir"));

        // Remonte jusqu’à trouver .git (racine du repo)
        File cur = dir;
        while (cur != null) {
            File git = new File(cur, ".git");
            if (git.exists() && git.isDirectory()) {
                File exp = new File(cur, "Export");
                if (!exp.exists()) exp.mkdirs();
                return exp;
            }
            cur = cur.getParentFile();
        }

        // Fallback : user.dir / Export
        File fallback = new File(dir, "Export");
        if (!fallback.exists()) fallback.mkdirs();
        return fallback;
    }

    private static void ensureDirExists(File dir) {
        if (dir != null && !dir.exists()) dir.mkdirs();
    }

    public static boolean exporterPNG(Component parent, GridPanel gridPanel) {
        if (gridPanel == null) return false;

        ensureDirExists(dossierParDefaut);

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Exporter la pièce en PNG");
        chooser.setFileFilter(new FileNameExtensionFilter("Image PNG (*.png)", "png"));
        chooser.setCurrentDirectory(dossierParDefaut);

        int res = chooser.showSaveDialog(parent);
        if (res != JFileChooser.APPROVE_OPTION) return false;

        File file = chooser.getSelectedFile();
        if(file == null) return false;

        if(!file.getName().toLowerCase().endsWith(".png")){
            file = new File(file.getParentFile(), file.getName()+".png");
        }

        dossierParDefaut = file.getParentFile();
        ensureDirExists(dossierParDefaut);

        try{
            Dimension size = gridPanel.getSize();
            if(size.width <= 0 || size.height <= 0 ) return false;

            BufferedImage img = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();

            gridPanel.printAll(g2);
            g2.dispose();
            ImageIO.write(img, "png", file);
            JOptionPane.showMessageDialog(parent,
                    "Export PNG réussi:\n" + file.getAbsolutePath(),
                    "Export", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, "Échec export PNG:\n" + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
