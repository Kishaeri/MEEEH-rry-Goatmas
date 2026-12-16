import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        JFrame frame = new JFrame("MEEEH-rry Goat-mas");
        frame.setSize(1280, 720);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // background music: plays on the menu and during the game
        SoundPlayer music = new SoundPlayer("sounds/music.wav");
        music.loop();

        // a CardLayout shows one screen at a time: "menu" or "game"
        CardLayout cards = new CardLayout();
        JPanel container = new JPanel(cards);

        MenuPanel menuPanel = new MenuPanel();
        GamePanel gamePanel = new GamePanel();

        container.add(menuPanel, "menu");
        container.add(gamePanel, "game");

        // Play button: start a fresh game and show the game screen
        menuPanel.playButton.addActionListener(e -> {
            gamePanel.startNewGame();
            cards.show(container, "game");
            SwingUtilities.invokeLater(() -> gamePanel.requestFocusInWindow());
        });

        // Reset progress button: ask first, then erase the unlocked goats and hats
        menuPanel.resetButton.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(frame,
                    "Erase all unlocked goats and hats and start again from level 1?",
                    "Reset progress", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) {
                gamePanel.resetProgress();
                JOptionPane.showMessageDialog(frame, "Progress erased. You are back to Brownie and the Santa hat!");
            }
        });

        // the speaker button on the menu: remember the choice
        menuPanel.onMuteChange = () -> SaveFile.save(gamePanel);

        // Quit button: close the program
        menuPanel.quitButton.addActionListener(e -> System.exit(0));

        // Menu button (shown when a round ends): go back to the menu
        gamePanel.menuButton.addActionListener(e -> cards.show(container, "menu"));

        frame.add(container);
        frame.setVisible(true);
    }
}