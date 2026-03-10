import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.*;
import javax.sound.sampled.*;
import javax.swing.*;

public class MemoryGame extends JFrame implements ActionListener {

    // ---------- PANELS ----------
    JPanel welcomePanel;
    JPanel menuPanel;
    JPanel gamePanel;
    JPanel gameTopPanel;

    // ---------- MENU SCREEN ----------
    JTextField playerName;
    JButton startBtn, leaderboardBtn, exitBtn;

    // ---------- GAME PANEL ----------
    JButton[] btn = new JButton[16];
    String[] images = {
            "img1.jpg", "img2.jpg", "img3.jpg", "img4.jpg",
            "img5.jpg", "img6.jpg", "img7.jpg", "img8.jpg"
    };
    ArrayList<String> cards = new ArrayList<>();
    int first = -1, second = -1;
    int matchCount = 0;

    // Timer
    JLabel timeLabel, movesLabel;
    javax.swing.Timer gameTimer;
    int remainingSeconds = 60;
    int moves = 0;

    JButton backBtn;

    javax.swing.Timer flipTimer;

    // ---------- CONSTRUCTOR ----------
    public MemoryGame() {
        setTitle("Memory Game");
        setSize(520, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new CardLayout());

        createWelcomeScreen();
        createMenuScreen();
        createGameScreen();

        setVisible(true);
    }

    // ---------- WELCOME SCREEN WITH IMAGE ----------
    void createWelcomeScreen() {

        welcomePanel = new JPanel() {
            Image bg = new ImageIcon("welcome.jpg").getImage(); // YOUR IMAGE FILE

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };

        welcomePanel.setLayout(new GridBagLayout());

        // START BUTTON
        JButton startWelcomeBtn = new JButton("START");
        startWelcomeBtn.setFont(new Font("Arial", Font.BOLD, 24));
        startWelcomeBtn.setForeground(Color.WHITE);
        startWelcomeBtn.setBackground(new Color(0, 128, 255));
        startWelcomeBtn.setFocusPainted(false);
        startWelcomeBtn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));

        startWelcomeBtn.addActionListener(e -> showMenu());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.SOUTH;
        gbc.insets = new Insets(0, 0, 40, 0);

        welcomePanel.add(startWelcomeBtn, gbc);

        add(welcomePanel, "welcome");

        // Show welcome first
        CardLayout cl = (CardLayout) getContentPane().getLayout();
        cl.show(getContentPane(), "welcome");
    }

    // ---------- MENU SCREEN ----------
    void createMenuScreen() {
        menuPanel = new JPanel();
        menuPanel.setBackground(new Color(60, 179, 113));
        menuPanel.setLayout(new GridBagLayout());

        JLabel menuTitle = new JLabel("MAIN MENU");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 28));
        menuTitle.setForeground(Color.WHITE);

        playerName = new JTextField(15);
        playerName.setFont(new Font("Arial", Font.PLAIN, 16));
        playerName.setBorder(BorderFactory.createTitledBorder("Enter Player Name"));

        startBtn = new JButton("START GAME");
        leaderboardBtn = new JButton("LEADERBOARD");
        exitBtn = new JButton("EXIT");

        JButton[] buttons = { startBtn, leaderboardBtn, exitBtn };
        for (JButton b : buttons) {
            b.setFont(new Font("Arial", Font.BOLD, 16));
            b.setForeground(Color.WHITE);
            b.setBackground(new Color(0, 128, 255));
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        }

        startBtn.addActionListener(e -> startGame());
        leaderboardBtn.addActionListener(e -> showLeaderboard());
        exitBtn.addActionListener(e -> System.exit(0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        menuPanel.add(menuTitle, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(15, 0, 0, 0);
        menuPanel.add(playerName, gbc);
        gbc.gridy = 2;
        menuPanel.add(startBtn, gbc);
        gbc.gridy = 3;
        menuPanel.add(leaderboardBtn, gbc);
        gbc.gridy = 4;
        menuPanel.add(exitBtn, gbc);

        add(menuPanel, "menu");
    }

    // ---------- GAME SCREEN ----------
    void createGameScreen() {

        gameTopPanel = new JPanel(new BorderLayout());
        gameTopPanel.setBackground(new Color(50, 50, 50));

        timeLabel = new JLabel("Time: 60s");
        timeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        timeLabel.setForeground(Color.WHITE);

        movesLabel = new JLabel("Moves: 0");
        movesLabel.setFont(new Font("Arial", Font.BOLD, 18));
        movesLabel.setForeground(Color.WHITE);

        backBtn = new JButton("BACK");
        backBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backBtn.setForeground(Color.WHITE);
        backBtn.setBackground(new Color(200, 0, 0));
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> backToMenu());

        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.add(timeLabel);

        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.add(movesLabel);

        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.add(backBtn);

        gameTopPanel.add(leftPanel, BorderLayout.WEST);
        gameTopPanel.add(centerPanel, BorderLayout.CENTER);
        gameTopPanel.add(rightPanel, BorderLayout.EAST);

        gamePanel = new JPanel(new GridLayout(4, 4, 5, 5));

        for (String img : images) {
            cards.add(img);
            cards.add(img);
        }
        Collections.shuffle(cards);

        for (int i = 0; i < 16; i++) {
            btn[i] = new JButton();
            btn[i].addActionListener(this);
            gamePanel.add(btn[i]);
        }

        JPanel container = new JPanel(new BorderLayout(5, 5));
        container.add(gameTopPanel, BorderLayout.NORTH);
        container.add(gamePanel, BorderLayout.CENTER);

        add(container, "game");
    }

    // ---------- NAVIGATION ----------
    void showMenu() {
        CardLayout cl = (CardLayout) getContentPane().getLayout();
        cl.show(getContentPane(), "menu");
    }

    void startGame() {
        if (playerName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your name!");
            return;
        }

        resetGame();

        remainingSeconds = 60;
        moves = 0;
        timeLabel.setText("Time: 60s");
        movesLabel.setText("Moves: 0");

        gameTimer = new javax.swing.Timer(1000, e -> {
            remainingSeconds--;
            timeLabel.setText("Time: " + remainingSeconds + "s");
            if (remainingSeconds <= 0) {
                gameTimer.stop();
                JOptionPane.showMessageDialog(this, "⏰ Time's up! Game Over!");
                backToMenu();
            }
        });
        gameTimer.start();

        CardLayout cl = (CardLayout) getContentPane().getLayout();
        cl.show(getContentPane(), "game");
    }

    void backToMenu() {
        if (gameTimer != null)
            gameTimer.stop();
        CardLayout cl = (CardLayout) getContentPane().getLayout();
        cl.show(getContentPane(), "menu");
    }

    void showLeaderboard() {
        JOptionPane.showMessageDialog(this, "Leaderboard feature coming soon!");
    }

    // ---------- GAME ----------
    public void actionPerformed(ActionEvent e) {
        for (int i = 0; i < btn.length; i++) {
            if (e.getSource() == btn[i]) {
                if (!btn[i].isEnabled())
                    return;

                playSound("click.wav");
                showImage(i);
                moves++;
                movesLabel.setText("Moves: " + moves);

                if (first == -1)
                    first = i;
                else if (second == -1 && i != first) {
                    second = i;
                    flipTimer = new javax.swing.Timer(900, ev -> checkMatch());
                    flipTimer.setRepeats(false);
                    flipTimer.start();
                }
            }
        }
    }

    void showImage(int i) {
        ImageIcon icon = new ImageIcon(cards.get(i));
        Image img = icon.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
        btn[i].setIcon(new ImageIcon(img));
    }

    void hideImage(int i) {
        btn[i].setIcon(null);
    }

    void checkMatch() {
        if (!cards.get(first).equals(cards.get(second))) {
            playSound("wrong.wav");
            hideImage(first);
            hideImage(second);
        } else {
            playSound("match.wav");
            btn[first].setEnabled(false);
            btn[second].setEnabled(false);
            matchCount++;
            if (matchCount == 8) {
                playSound("win.wav");
                if (gameTimer != null)
                    gameTimer.stop();
                JOptionPane.showMessageDialog(this,
                        "🎉 Congratulations " + playerName.getText() + "! You Win!\nMoves: " + moves + "\nTime left: "
                                + remainingSeconds + "s");
            }
        }
        first = -1;
        second = -1;
    }

    void resetGame() {
        matchCount = 0;
        first = -1;
        second = -1;
        cards.clear();
        for (String img : images) {
            cards.add(img);
            cards.add(img);
        }
        Collections.shuffle(cards);
        for (int i = 0; i < 16; i++) {
            btn[i].setIcon(null);
            btn[i].setEnabled(true);
        }
    }

    // ---------- SOUND ----------
    void playSound(String path) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(path));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
        } catch (Exception e) {
            System.out.println("Sound Error: " + e);
        }
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {
        new MemoryGame();
    }
}