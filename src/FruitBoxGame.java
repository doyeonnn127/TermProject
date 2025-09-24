import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.List;
import java.util.ArrayList;

public class FruitBoxGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Fruit Box A");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setResizable(false);

            CardLayout cardLayout = new CardLayout();
            JPanel container = new JPanel(cardLayout);

            // 시작 화면
            JPanel startPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.setColor(new Color(198, 239, 168)); 
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            startPanel.setLayout(null); 

            startPanel.setLayout(new BoxLayout(startPanel, BoxLayout.Y_AXIS));

            //제목
            JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
            titlePanel.setOpaque(false); // 배경 투명

            JLabel appleLeft = new JLabel("🍎"); //이쁜 UI를 위해
            appleLeft.setFont(new Font("SansSerif", Font.BOLD, 36));
            appleLeft.setForeground(new Color(238, 128, 128)); 

            JLabel text = new JLabel("짭사과 게임");
            text.setFont(new Font("SansSerif", Font.BOLD, 36));
            text.setForeground(Color.WHITE);

            JLabel appleRight = new JLabel("🍎");
            appleRight.setFont(new Font("SansSerif", Font.BOLD, 36));
            appleRight.setForeground(new Color(238, 128, 128));

            titlePanel.add(appleLeft);
            titlePanel.add(text);
            titlePanel.add(appleRight);

            // 버튼
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            buttonPanel.setOpaque(false);
            buttonPanel.setPreferredSize(new Dimension(0, 100));
            
            JButton startBtn = new JButton("게임 시작");
            startBtn.setFont(new Font("SansSerif", Font.BOLD, 20));
            startBtn.setBackground(new Color(239, 168, 168)); 
            startBtn.setForeground(Color.WHITE);
            startBtn.setFocusPainted(false);
            startBtn.setPreferredSize(new Dimension(150, 50)); // 버튼크기

            
         // 수직 정렬
            titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT); // 가로중앙
            startBtn.setAlignmentX(Component.CENTER_ALIGNMENT); // 가로중앙정렬
            startPanel.add(Box.createVerticalGlue());   // 위쪽 여백
            startPanel.add(titlePanel);
            startPanel.add(Box.createRigidArea(new Dimension(0, 20))); // 제목과 버튼 간격
            startPanel.add(startBtn);
            startPanel.add(Box.createVerticalGlue()); 


            // 게임 화면 (보드 + HUD)
            GamePanel board = new GamePanel(12, 20, 30);
            JPanel gameScreen = new JPanel(new BorderLayout());
            gameScreen.add(board, BorderLayout.CENTER);
            gameScreen.add(board.makeHud(), BorderLayout.SOUTH);

            container.add(startPanel, "START");
            container.add(gameScreen, "GAME");

            f.add(container);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);

            // 화면 전환
            startBtn.addActionListener(e -> {
                cardLayout.show(container, "GAME");
                board.startTimer(60);
            });
        });
    }
}





class GamePanel extends JPanel {
    private final int rows, cols, cellSize;
    private Integer[][] grid; //빈칸
    private Point dragStart, dragEnd;
    private int score = 0;
    private int timeLeft = 60; //시간제한
    private JLabel statusLabel, timerLabel;
    private javax.swing.Timer countdownTimer; 

    GamePanel(int rows, int cols, int cellSize) {
        this.rows = rows;
        this.cols = cols;
        this.cellSize = cellSize;

        setPreferredSize(new Dimension(cols * cellSize, rows * cellSize));
        setBackground(Color.WHITE);
        generateGrid();

        MouseAdapter ma = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                dragStart = e.getPoint();
                dragEnd   = dragStart;
                repaint();
            }
            @Override public void mouseDragged(MouseEvent e) {
                dragEnd = e.getPoint();
                repaint();
            }
            @Override public void mouseReleased(MouseEvent e) {
                if (dragStart != null) {
                    Rectangle sel = makeRect(dragStart, dragEnd);
                    sel.grow(10, 10); //드래그 잘되도록
                    List<Point> cells = selectedCells(sel);
                    int sum = cells.stream().mapToInt(p -> grid[p.y][p.x] == null ? 0 : grid[p.y][p.x]).sum();

                    if (sum == 10 && !cells.isEmpty()) {
                        score += 10;
                        // 선택되면 사라지게 
                        for (Point p : cells) grid[p.y][p.x] = null;
                    }

                    dragStart = dragEnd = null;
                    updateStatus();
                    repaint();
                }
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    JPanel makeHud() {
        JPanel hud = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel();
        timerLabel = new JLabel();
        updateStatus();

        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(e -> {
            generateGrid();
            score = 0; timeLeft = 60;
            updateStatus(); repaint();
            if (countdownTimer != null) countdownTimer.restart();
        });

        hud.add(statusLabel);
        hud.add(timerLabel);
        hud.add(resetBtn);
        return hud;
    }

    void startTimer(int seconds) {
        timeLeft = seconds;
        countdownTimer = new javax.swing.Timer(1000, e -> {
            timeLeft--;
            updateStatus();
            if (timeLeft <= 0) {
                countdownTimer.stop();
                JOptionPane.showMessageDialog(this, "시간 종료! 점수: " + score);
            }
        });
        countdownTimer.start();
    }

    private void updateStatus() {
        if (statusLabel != null) {
            statusLabel.setText("점수: " + score + "   ");
        }
        if (timerLabel != null) {
            timerLabel.setText("남은 시간: " + timeLeft + "초");
        }
    }

    private void generateGrid() {
        Random r = new Random();
        grid = new Integer[rows][cols];

        //랜덤으로 채우기
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                grid[y][x] = 1 + r.nextInt(9); 
            }
        }

        //합 10 되는 쌍이 하나도 없으면 강제로 만들기
        if (!existsSum10Pair()) {
            // 두 칸을 랜덤으로 뽑고, 합=10 되도록 값 보정
            int y1 = r.nextInt(rows), x1 = r.nextInt(cols);
            int y2 = r.nextInt(rows), x2 = r.nextInt(cols);

            int a = 1 + r.nextInt(8); 
            int b = 10 - a;          

            grid[y1][x1] = a;
            grid[y2][x2] = b;
        }
    }

    // 합 10 되는 쌍이 존재하는지 검사
    private boolean existsSum10Pair() {
        for (int y1 = 0; y1 < rows; y1++) {
            for (int x1 = 0; x1 < cols; x1++) {
                for (int y2 = 0; y2 < rows; y2++) {
                    for (int x2 = 0; x2 < cols; x2++) {
                        if (!(x1 == x2 && y1 == y2) && grid[y1][x1] != null && grid[y2][x2] != null) {
                            if (grid[y1][x1] + grid[y2][x2] == 10) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }


    private Rectangle makeRect(Point a, Point b) {
        int x = Math.min(a.x, b.x);
        int y = Math.min(a.y, b.y);
        int w = Math.abs(a.x - b.x);
        int h = Math.abs(a.y - b.y);
        return new Rectangle(x, y, w, h);
    }

    private List<Point> selectedCells(Rectangle sel) {
        List<Point> list = new ArrayList<>();
        if (sel == null) return list;

        for (int y = 0; y < rows; y++)
            for (int x = 0; x < cols; x++) {
                int cx = x * cellSize + cellSize / 2;
                int cy = y * cellSize + cellSize / 2;
                if (sel.contains(cx, cy) && grid[y][x] != null)
                    list.add(new Point(x, y));
            }
        return list;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D gg = (Graphics2D) g;

        // 원, 숫자
        for (int y = 0; y < rows; y++)
            for (int x = 0; x < cols; x++) {
                if (grid[y][x] != null) {
                    int cx = x * cellSize;
                    int cy = y * cellSize;
                    int pad = 6;
                    int diameter  = cellSize - pad * 2;

                    gg.setColor(new Color(238,128,128)); // 빨간 원
                    gg.fillOval(cx + pad, cy + pad, diameter, diameter);

                    gg.setColor(Color.WHITE);
                    gg.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
                    String s = String.valueOf(grid[y][x]);
                    FontMetrics fm = gg.getFontMetrics();

                    int tx = cx + (cellSize - fm.stringWidth(s)) / 2;
                    int ty = cy + (cellSize + fm.getAscent() - fm.getDescent()) / 2;

                    gg.drawString(s, tx, ty);
                }
            }

        // 드래그 영역 UI
        if (dragStart != null && dragEnd != null) {
            Rectangle r = makeRect(dragStart, dragEnd);
            gg.setColor(new Color(0, 120, 215, 60));
            gg.fill(r);
            gg.setColor(new Color(0, 120, 215));
            gg.setStroke(new BasicStroke(2f));
            gg.draw(r);
        }
    }
}
