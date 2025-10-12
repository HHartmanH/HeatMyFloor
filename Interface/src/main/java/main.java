
import javax.swing.JFrame;

/*
La classe Main a été inspirée en grande partie de la classe main tirée du
tutoriel pour utiliser Maven sur le Wiki du cours
*/

public class Main {

    public static void main(String[] args)
    {
        gui.MainWindow mainWindow = new gui.MainWindow();
        mainWindow.setExtendedState(mainWindow.getExtendedState() | JFrame.MAXIMIZED_BOTH);
        mainWindow.setVisible(true);
    }
}
