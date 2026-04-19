package com.minesweeper.ui;

import com.minesweeper.util.SoundUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CoolMinesweeper extends JFrame {
    // 状态栏组件
    private JLabel minesLabel;
    private JLabel timeLabel;
    private JButton resetButton;
    private JButton musicButton;

    // 游戏面板
    private BoardPanel boardPanel;

    // 计时器
    private Timer swingTimer;
    private int elapsedSeconds;
    private boolean gameActive;

    // 当前难度设置
    private int rows = 16;
    private int cols = 16;
    private int mines = 40;

    private Point originalLocation;

    public CoolMinesweeper() {
        setTitle("✨ 炫酷扫雷 ✨");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 设置窗口背景渐变
        JPanel contentPane = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setPaint(new GradientPaint(0, 0, new Color(30, 30, 50),
                        getWidth(), getHeight(), new Color(10, 10, 30)));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        contentPane.setOpaque(false);
        setContentPane(contentPane);

        // 创建菜单栏
        createMenuBar();

        // 创建状态栏
        createStatusBar();

        // 创建游戏面板
        boardPanel = new BoardPanel(rows, cols, mines, this);
        add(boardPanel, BorderLayout.CENTER);

        // 计时器
        swingTimer = new Timer(1000, e -> {
            if (gameActive) {
                elapsedSeconds++;
                timeLabel.setText("⏱️ 时间: " + elapsedSeconds);
            }
        });

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);

        originalLocation = getLocation();

        // 初始化背景音乐
        SoundUtil.initBackgroundMusic(musicButton);

        // 开场小闪屏
        showSplashScreen();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(50, 50, 70));
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JMenu gameMenu = new JMenu("游戏");
        gameMenu.setForeground(Color.WHITE);
        JMenuItem newGameItem = new JMenuItem("新游戏");
        newGameItem.addActionListener(e -> resetGame());
        gameMenu.add(newGameItem);

        JMenu difficultyMenu = new JMenu("难度");
        difficultyMenu.setForeground(Color.WHITE);
        JMenuItem beginnerItem = new JMenuItem("初级 (9x9, 10雷)");
        beginnerItem.addActionListener(e -> setDifficulty(9, 9, 10));
        JMenuItem intermediateItem = new JMenuItem("中级 (16x16, 40雷)");
        intermediateItem.addActionListener(e -> setDifficulty(16, 16, 40));
        JMenuItem expertItem = new JMenuItem("高级 (16x30, 99雷)");
        expertItem.addActionListener(e -> setDifficulty(16, 30, 99));
        JMenuItem customItem = new JMenuItem("自定义...");
        customItem.addActionListener(e -> showCustomDialog());
        difficultyMenu.add(beginnerItem);
        difficultyMenu.add(intermediateItem);
        difficultyMenu.add(expertItem);
        difficultyMenu.add(customItem);

        gameMenu.add(difficultyMenu);
        gameMenu.addSeparator();
        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.addActionListener(e -> System.exit(0));
        gameMenu.add(exitItem);

        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
    }

    private void createStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        statusBar.setOpaque(false);
        minesLabel = createStyledLabel("💣 剩余: " + mines);
        timeLabel = createStyledLabel("⏱️ 时间: 0");
        resetButton = new JButton("😊");
        resetButton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        resetButton.setFocusPainted(false);
        resetButton.setBorder(BorderFactory.createRaisedBevelBorder());
        resetButton.setBackground(new Color(80, 80, 100));
        resetButton.addActionListener(e -> resetGame());

        // 音乐开关按钮
        musicButton = new JButton("🎵");
        musicButton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        musicButton.setFocusPainted(false);
        musicButton.setBorder(BorderFactory.createRaisedBevelBorder());
        musicButton.setBackground(new Color(80, 80, 100));

        statusBar.add(minesLabel);
        statusBar.add(resetButton);
        statusBar.add(timeLabel);
        statusBar.add(musicButton);
        add(statusBar, BorderLayout.NORTH);
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        label.setBorder(new EmptyBorder(5, 10, 5, 10));
        return label;
    }

    private void showSplashScreen() {
        JWindow splash = new JWindow(this);
        JLabel splashLabel = new JLabel("✨ 扫雷王者 ✨", SwingConstants.CENTER);
        splashLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        splashLabel.setForeground(Color.WHITE);
        splashLabel.setBackground(new Color(0, 0, 0, 180));
        splashLabel.setOpaque(true);
        splashLabel.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
        splash.getContentPane().add(splashLabel);
        splash.setSize(300, 150);
        splash.setLocationRelativeTo(this);
        splash.setVisible(true);
        Timer timer = new Timer(1500, e -> splash.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    public void resetGame() {
        gameActive = false;
        elapsedSeconds = 0;
        timeLabel.setText("⏱️ 时间: 0");
        minesLabel.setText("💣 剩余: " + mines);
        boardPanel.resetGame(rows, cols, mines);
        resetButton.setText("😊");
        setLocation(originalLocation);
        repaint();
    }

    private void setDifficulty(int r, int c, int m) {
        rows = r;
        cols = c;
        mines = m;
        resetGame();
        pack();
        setLocationRelativeTo(null);
        originalLocation = getLocation();
    }

    private void showCustomDialog() {
        JTextField rowsField = new JTextField(String.valueOf(rows), 5);
        JTextField colsField = new JTextField(String.valueOf(cols), 5);
        JTextField minesField = new JTextField(String.valueOf(mines), 5);

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("行数 (9-30):"));
        panel.add(rowsField);
        panel.add(new JLabel("列数 (9-30):"));
        panel.add(colsField);
        panel.add(new JLabel("雷数:"));
        panel.add(minesField);

        int result = JOptionPane.showConfirmDialog(this, panel, "自定义难度",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int r = Integer.parseInt(rowsField.getText().trim());
                int c = Integer.parseInt(colsField.getText().trim());
                int m = Integer.parseInt(minesField.getText().trim());
                if (r < 9 || r > 30 || c < 9 || c > 30) {
                    JOptionPane.showMessageDialog(this, "行数和列数必须在9到30之间！");
                    return;
                }
                int maxMines = r * c - 9;
                if (m < 1 || m > maxMines) {
                    JOptionPane.showMessageDialog(this, "雷数必须在1到" + maxMines + "之间！");
                    return;
                }
                setDifficulty(r, c, m);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "请输入有效的数字！");
            }
        }
    }

    /** 窗口抖动 */
    public void shakeWindow() {
        final Point original = getLocation();
        final int shakeDistance = 8;
        final int shakeCount = 6;

        Toolkit.getDefaultToolkit().beep();

        Timer timer = new Timer(0, null);
        timer.addActionListener(new ActionListener() {
            int step = 0;
            @Override
            public void actionPerformed(ActionEvent e) {
                if (step < shakeCount) {
                    setLocation(original.x - shakeDistance, original.y);
                    step++;
                } else if (step < shakeCount * 2) {
                    setLocation(original.x + shakeDistance, original.y);
                    step++;
                } else {
                    setLocation(original);
                    timer.stop();
                }
                repaint();
            }
        });
        timer.setInitialDelay(0);
        timer.setDelay(50);
        timer.start();
    }

    // Getter 方法供 BoardPanel 使用
    public Timer getSwingTimer() { return swingTimer; }
    public boolean isGameActive() { return gameActive; }
    public void setGameActive(boolean active) { this.gameActive = active; }
    public int getElapsedSeconds() { return elapsedSeconds; }
    public void setElapsedSeconds(int seconds) { this.elapsedSeconds = seconds; }
    public void setElapsedSecondsText(int seconds) {
        this.elapsedSeconds = seconds;
        timeLabel.setText("⏱️ 时间: " + seconds);
    }
    public void updateMinesLabel(int remaining) {
        minesLabel.setText("💣 剩余: " + remaining);
    }
    public void setResetButtonText(String text) {
        resetButton.setText(text);
    }
    public int getMines() { return mines; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
}