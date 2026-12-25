import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;

/**
 * Represents the welcome screen view of the application.
 * This screen provides an entry point to the main application by displaying a button that navigates to the World Map view.
 */
public class WelcomeScreenView {
    private JFrame frame;  // The main window frame for the welcome screen
    private JButton button;  // The button that triggers navigation to the World Map view
    private static int musicVolume = 75;  // The music volume slider's position (0 to 100), kept while the game is open

    /**
     * Constructs and initializes the WelcomeScreenView.
     * Sets up the JFrame, adds a background image, and creates a button that leads to the World Map view.
     */
    public WelcomeScreenView() {
        frame = new JFrame("Welcome Screen");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setScreenSize(frame);

        // Create a JPanel with a background image
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon backgroundImage = new ImageIcon("Images/HomeScreen.png");
                g.drawImage(backgroundImage.getImage(), 0, 0, getWidth(), getHeight(), this);
            }
        };

        panel.setLayout(null);

        // Play button info
        ImageIcon playButtonIcon = new ImageIcon("Images/PlayButton.png");
        Image playButtonImage = playButtonIcon.getImage().getScaledInstance(350, 250, Image.SCALE_SMOOTH);
        ImageIcon resizedPlayButtonIcon = new ImageIcon(playButtonImage);

        button = new JButton(resizedPlayButtonIcon);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.addActionListener(e -> {
            new WorldMapView();  // Open the World Map view
            frame.dispose();  // Close the welcome screen window
        });

        button.setBounds(500, 570, 350, 250);
        panel.add(button);

        // Slider that sets the music volume, hidden until the sound button is clicked
        JSlider volumeSlider = createVolumeSlider();
        volumeSlider.setBounds(1035, 765, 220, 60);
        volumeSlider.setVisible(false);
        panel.add(volumeSlider);

        // Sound button info
        ImageIcon soundButtonIcon = new ImageIcon("Images/SoundButton.png");
        Image soundButtonImage = soundButtonIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
        ImageIcon resizedSoundButtonIcon = new ImageIcon(soundButtonImage);

        JButton soundButton = new JButton(resizedSoundButtonIcon);
        soundButton.setOpaque(false);
        soundButton.setContentAreaFilled(false);
        soundButton.setBorderPainted(false);
        soundButton.setFocusPainted(false);
        soundButton.addActionListener(e -> {
            volumeSlider.setVisible(!volumeSlider.isVisible());  // Show or hide the slider
        });

        soundButton.setBounds(1265, 765, 60, 60);
        panel.add(soundButton);

        frame.add(panel);
        frame.setVisible(true);

    }

    /**
     * Creates the music volume slider, drawn to match the game's buttons.
     *
     * @return The JSlider used to set the music volume.
     */
    private JSlider createVolumeSlider() {
        Image sliderBackground = new ImageIcon("Images/SoundPanel.png").getImage();

        JSlider slider = new JSlider(0, 100, musicVolume) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.drawImage(sliderBackground, 0, 0, getWidth(), getHeight(), this);
                super.paintComponent(g);
            }
        };

        // Draw a plain black line with a round knob instead of the default slider
        slider.setUI(new BasicSliderUI(slider) {
            @Override
            public void paintTrack(Graphics g) {
                g.setColor(Color.BLACK);
                g.fillRoundRect(trackRect.x, trackRect.y + trackRect.height / 2 - 2, trackRect.width, 4, 4, 4);
            }

            @Override
            public void paintThumb(Graphics g) {
                g.setColor(Color.BLACK);
                g.fillOval(thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height);
            }

            @Override
            public void paintFocus(Graphics g) {
                // No focus border
            }

            @Override
            protected Dimension getThumbSize() {
                return new Dimension(18, 18);
            }
        });

        slider.setOpaque(false);
        slider.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));  // Keep the knob inside the background
        slider.addChangeListener(e -> {
            musicVolume = slider.getValue();  // Used the next time a game starts
        });
        return slider;
    }

    /**
     * Sets the size and location of the JFrame.
     *
     * @param frame The JFrame to set the size and location for.
     */
    public static void setScreenSize(JFrame frame) {
        frame.setSize(1400, 900);
        frame.setLocationRelativeTo(null);  // Center the frame on the screen
    }

    /**
     * Gets the music volume chosen on the welcome screen, in the form WAVPlayer uses.
     * WAVPlayer is almost silent below 0.5, so the slider covers 0.5 to 0.9, and 0 turns the music off.
     *
     * @return The music volume (a value between 0.0 and 1.0).
     */
    public static float getMusicVolume() {
        if (musicVolume == 0) {
            return 0.0f;
        }
        return 0.5f + 0.4f * musicVolume / 100;
    }

    /**
     * Gets the JFrame for this view.
     *
     * @return The JFrame for the welcome screen.
     */
    public JFrame getFrame() {
        return frame;
    }

    /**
     * Gets the JButton for the welcome screen.
     *
     * @return The JButton used to navigate to the World Map view.
     */
    public JButton getButton() {
        return button;
    }

    /**
     * The main method to launch the WelcomeScreenView.
     * This creates an instance of the WelcomeScreenView class to display the welcome screen.
     *
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        new WelcomeScreenView();
    }
}
