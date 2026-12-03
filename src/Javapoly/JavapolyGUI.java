package Javapoly;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Swing GUI for Javapoly that connects directly to the GameState model
 * without modifying any model classes.
 *
 * @author Pratham Singh
 * @version Dec 3, 2026
 */
public final class JavapolyGUI extends JFrame
{
    private static final long serialVersionUID = 1L;

    private static final Color[] PLAYER_COLORS = {
        new Color(220, 53, 69),
        new Color(13, 110, 253),
        new Color(25, 135, 84),
        new Color(255, 159, 28)
    };

    private static final Color BOARD_BG = new Color(214, 234, 218);
    private static final Color TILE_BG = new Color(248, 250, 248);

    private transient GameState gameState;
    private Random random;
    private int lastRoll;
    private transient PropertySpace pendingBuy;
    private transient PropertySpace pendingBuild;

    private BoardPanel boardPanel;
    private JComboBox<Integer> playerCountBox;
    private JLabel turnLabel;
    private JLabel statusLabel;
    private JButton rollButton;
    private JButton buyButton;
    private JButton buildButton;
    private JButton skipButton;
    private JButton bailButton;
    private JButton jailWaitButton;
    private JPanel playersPanel;
    private JTextArea logArea;

    /**
     * Creates and initializes the Javapoly Swing window.
     */
    public JavapolyGUI()
    {
        super("Javapoly");
        this.gameState = new GameState();
        this.random = new Random();
        this.lastRoll = 0;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 242, 245));

        boardPanel = new BoardPanel();
        boardPanel.setPreferredSize(new Dimension(680, 680));

        JPanel boardWrapper = new JPanel(new BorderLayout());
        boardWrapper.setBorder(new EmptyBorder(10, 10, 10, 0));
        boardWrapper.setOpaque(false);
        boardWrapper.add(boardPanel, BorderLayout.CENTER);
        add(boardWrapper, BorderLayout.CENTER);

        add(buildSidePanel(), BorderLayout.EAST);

        startNewGame(2);

        pack();
        setMinimumSize(new Dimension(1020, 720));
        setLocationRelativeTo(null);
    }

    private JPanel buildSidePanel()
    {
        JPanel side = new JPanel(new BorderLayout(0, 10));
        side.setPreferredSize(new Dimension(340, 680));
        side.setBorder(new EmptyBorder(10, 0, 10, 10));
        side.setOpaque(false);

        JPanel topControls = new JPanel();
        topControls.setLayout(new BoxLayout(topControls, BoxLayout.Y_AXIS));
        topControls.setOpaque(false);

        JPanel setupCard = createCardPanel();
        setupCard.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JLabel playersLbl = new JLabel("Players:");
        playersLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        playerCountBox = new JComboBox<Integer>(new Integer[] { 2, 3, 4 });
        JButton newGameBtn = new JButton("New Game");
        newGameBtn.addActionListener(e -> {
            Integer selected = (Integer)playerCountBox.getSelectedItem();
            if (selected != null)
            {
                startNewGame(selected.intValue());
            }
        });
        setupCard.add(playersLbl);
        setupCard.add(playerCountBox);
        setupCard.add(newGameBtn);
        topControls.add(setupCard);
        topControls.add(Box.createVerticalStrut(8));

        JPanel turnCard = createCardPanel();
        turnCard.setLayout(new BorderLayout(0, 6));
        turnLabel = new JLabel("Player 1's Turn");
        turnLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        statusLabel = new JLabel("Click Roll Die to start.");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(70, 75, 80));

        JPanel buttonGrid = new JPanel(new GridLayout(3, 2, 6, 6));
        buttonGrid.setOpaque(false);

        rollButton = new JButton("Roll Die");
        skipButton = new JButton("Skip / End Turn");
        buyButton = new JButton("Buy Property");
        buildButton = new JButton("Build House");
        bailButton = new JButton("Pay $50 Bail");
        jailWaitButton = new JButton("Wait / Use Card");

        rollButton.addActionListener(e -> onRoll());
        buyButton.addActionListener(e -> onBuy());
        buildButton.addActionListener(e -> onBuild());
        skipButton.addActionListener(e -> onSkip());
        bailButton.addActionListener(e -> onPayBail());
        jailWaitButton.addActionListener(e -> onJailWait());

        buttonGrid.add(rollButton);
        buttonGrid.add(skipButton);
        buttonGrid.add(buyButton);
        buttonGrid.add(buildButton);
        buttonGrid.add(bailButton);
        buttonGrid.add(jailWaitButton);

        JPanel turnHeader = new JPanel(new GridLayout(2, 1, 0, 2));
        turnHeader.setOpaque(false);
        turnHeader.add(turnLabel);
        turnHeader.add(statusLabel);

        turnCard.add(turnHeader, BorderLayout.NORTH);
        turnCard.add(buttonGrid, BorderLayout.CENTER);
        topControls.add(turnCard);
        topControls.add(Box.createVerticalStrut(8));

        playersPanel = createCardPanel();
        playersPanel.setLayout(new BoxLayout(playersPanel, BoxLayout.Y_AXIS));
        topControls.add(playersPanel);

        side.add(topControls, BorderLayout.NORTH);

        JPanel logCard = createCardPanel();
        logCard.setLayout(new BorderLayout(0, 4));
        JLabel logTitle = new JLabel("Game Log");
        logTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        JScrollPane scroll = new JScrollPane(logArea);
        logCard.add(logTitle, BorderLayout.NORTH);
        logCard.add(scroll, BorderLayout.CENTER);

        side.add(logCard, BorderLayout.CENTER);
        return side;
    }

    private JPanel createCardPanel()
    {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 215, 220), 1),
            new EmptyBorder(8, 10, 8, 10)));
        return panel;
    }

    private void startNewGame(int playerCount)
    {
        gameState.startGame(playerCount);
        lastRoll = 0;
        pendingBuy = null;
        pendingBuild = null;
        logArea.setText("");
        appendLog("Started a new " + playerCount + "-player Javapoly game!");
        refreshUI("Click Roll Die to begin.");
    }

    private void onRoll()
    {
        if (gameState.isGameOver() || pendingBuy != null || pendingBuild != null)
        {
            return;
        }
        Player current = gameState.getCurrentPlayer();
        if (current.isInJail())
        {
            return;
        }

        int beforeMoney = current.getMoney();
        int roll = random.nextInt(6) + 1;
        lastRoll = roll;

        Space landed = gameState.moveCurrentPlayer(roll);
        appendLog(current.getName() + " rolled " + roll + " -> " + landed.getName());

        if (current.getMoney() > beforeMoney)
        {
            appendLog(current.getName() + " passed GO and collected $200!");
        }

        if (current.isInJail())
        {
            appendLog(current.getName() + " was sent to Jail!");
            finishTurn();
            return;
        }

        if (landed instanceof PropertySpace)
        {
            PropertySpace prop = (PropertySpace)landed;
            if (prop.getOwner() == null)
            {
                if (current.getMoney() >= prop.getCost())
                {
                    pendingBuy = prop;
                    refreshUI("Buy " + prop.getName() + " ($" + prop.getCost() + ") or Skip?");
                    return;
                }
                appendLog(current.getName() + " cannot afford " + prop.getName()
                    + " ($" + prop.getCost() + ").");
            }
            else if (prop.getOwner() != current)
            {
                Player owner = prop.getOwner();
                int rent = prop.getRent();
                gameState.payRent(prop);
                appendLog(current.getName() + " paid $" + rent + " rent to "
                    + owner.getName() + ".");
                if (current.isBankrupt())
                {
                    appendLog(current.getName() + " went bankrupt!");
                }
            }
            else if (prop.getHouses() < 5 && current.getMoney() >= prop.getHouseCost())
            {
                pendingBuild = prop;
                String label = (prop.getHouses() == 4) ? "hotel" : "house";
                refreshUI("Build a " + label + " on " + prop.getName()
                    + " ($" + prop.getHouseCost() + ") or Skip?");
                return;
            }
        }
        else if (landed instanceof CardSpace
            || "CHANCE".equalsIgnoreCase(landed.getEffect())
            || "COMMUNITY".equalsIgnoreCase(landed.getEffect()))
        {
            String deckType = "CHANCE".equalsIgnoreCase(landed.getEffect())
                ? "chance" : "community";
            try
            {
                EventCard card = gameState.drawCard(deckType);
                appendLog("Card (" + deckType + "): " + card.getDescription());
                if (current.isBankrupt())
                {
                    appendLog(current.getName() + " went bankrupt!");
                }
            }
            catch (IllegalStateException ex)
            {
                appendLog("Error: " + ex.getMessage());
            }
        }
        else if ("TAX".equalsIgnoreCase(landed.getEffect()))
        {
            int tax = gameState.payTax(landed);
            appendLog(current.getName() + " paid $" + tax + " for "
                + landed.getName() + ".");
            if (current.isBankrupt())
            {
                appendLog(current.getName() + " went bankrupt!");
            }
        }

        finishTurn();
    }

    private void onBuy()
    {
        if (pendingBuy == null || gameState.isGameOver())
        {
            return;
        }
        Player current = gameState.getCurrentPlayer();
        PropertySpace prop = pendingBuy;
        pendingBuy = null;
        if (gameState.buyProperty(prop))
        {
            appendLog(current.getName() + " bought " + prop.getName()
                + " for $" + prop.getCost() + ".");
        }
        finishTurn();
    }

    private void onBuild()
    {
        if (pendingBuild == null || gameState.isGameOver())
        {
            return;
        }
        Player current = gameState.getCurrentPlayer();
        PropertySpace prop = pendingBuild;
        pendingBuild = null;
        if (gameState.buildHouse(prop))
        {
            String label = (prop.getHouses() == 5) ? "a hotel" : "house #" + prop.getHouses();
            appendLog(current.getName() + " built " + label + " on "
                + prop.getName() + " (Rent: $" + prop.getRent() + ").");
        }
        finishTurn();
    }

    private void onSkip()
    {
        if (pendingBuy != null)
        {
            appendLog(gameState.getCurrentPlayer().getName()
                + " declined to buy " + pendingBuy.getName() + ".");
            pendingBuy = null;
            finishTurn();
        }
        else if (pendingBuild != null)
        {
            appendLog(gameState.getCurrentPlayer().getName()
                + " skipped building on " + pendingBuild.getName() + ".");
            pendingBuild = null;
            finishTurn();
        }
    }

    private void onPayBail()
    {
        if (gameState.isGameOver())
        {
            return;
        }
        Player current = gameState.getCurrentPlayer();
        if (!current.isInJail())
        {
            return;
        }
        try
        {
            gameState.handleJailTurn(current, true);
            appendLog(current.getName() + " paid $50 bail and left Jail!");
            refreshUI("Released from Jail! Click Roll Die.");
        }
        catch (IllegalArgumentException ex)
        {
            appendLog("Error: " + ex.getMessage());
            boolean released = gameState.handleJailTurn(current, false);
            if (released)
            {
                appendLog(current.getName() + " was released from Jail!");
                refreshUI("Released from Jail! Click Roll Die.");
            }
            else
            {
                appendLog(current.getName() + " stays in Jail (Turn "
                    + current.getJailTurns() + "/3).");
                finishTurn();
            }
        }
    }

    private void onJailWait()
    {
        if (gameState.isGameOver())
        {
            return;
        }
        Player current = gameState.getCurrentPlayer();
        if (!current.isInJail())
        {
            return;
        }
        int cardsBefore = current.getGetOutOfJailCards();
        boolean released = gameState.handleJailTurn(current, false);
        if (released)
        {
            if (current.getGetOutOfJailCards() < cardsBefore)
            {
                appendLog(current.getName() + " used a Get Out of Jail Free card!");
            }
            else
            {
                appendLog(current.getName() + " served 3 turns and left Jail!");
            }
            refreshUI("Released from Jail! Click Roll Die.");
        }
        else
        {
            appendLog(current.getName() + " remains in Jail (Turn "
                + current.getJailTurns() + "/3).");
            finishTurn();
        }
    }

    private void finishTurn()
    {
        if (gameState.isGameOver())
        {
            Player winner = gameState.getWinner();
            String msg = (winner != null)
                ? ("Game Over! " + winner.getName() + " wins with $" + winner.getMoney() + "!")
                : "Game Over!";
            appendLog(msg);
            refreshUI(msg);
            JOptionPane.showMessageDialog(this, msg, "Javapoly - Winner",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        gameState.nextTurn();
        Player next = gameState.getCurrentPlayer();
        if (next.isInJail())
        {
            refreshUI(next.getName() + " is in Jail. Pay $50 bail or Wait/Use Card.");
        }
        else
        {
            refreshUI("Click Roll Die for " + next.getName() + ".");
        }
    }

    private void refreshUI(String statusText)
    {
        Player current = gameState.getCurrentPlayer();
        int currentIdx = getPlayerIndex(current);
        Color activeColor = PLAYER_COLORS[Math.max(0, currentIdx) % PLAYER_COLORS.length];

        if (gameState.isGameOver())
        {
            turnLabel.setText("Game Over");
            turnLabel.setForeground(new Color(40, 40, 40));
        }
        else
        {
            turnLabel.setText(current.getName() + "'s Turn");
            turnLabel.setForeground(activeColor);
        }
        statusLabel.setText(statusText);

        boolean over = gameState.isGameOver();
        boolean inJail = !over && current.isInJail();
        boolean hasBuy = !over && pendingBuy != null;
        boolean hasBuild = !over && pendingBuild != null;

        rollButton.setEnabled(!over && !inJail && !hasBuy && !hasBuild);
        buyButton.setEnabled(hasBuy);
        buildButton.setEnabled(hasBuild);
        skipButton.setEnabled(hasBuy || hasBuild);
        bailButton.setEnabled(inJail);
        jailWaitButton.setEnabled(inJail);

        buyButton.setText(hasBuy ? ("Buy ($" + pendingBuy.getCost() + ")") : "Buy Property");
        if (hasBuild)
        {
            String type = (pendingBuild.getHouses() == 4) ? "Hotel" : "House";
            buildButton.setText("Build " + type + " ($" + pendingBuild.getHouseCost() + ")");
        }
        else
        {
            buildButton.setText("Build House");
        }

        rebuildPlayersPanel();
        boardPanel.repaint();
    }

    private void rebuildPlayersPanel()
    {
        playersPanel.removeAll();
        JLabel header = new JLabel("Standings");
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setAlignmentX(LEFT_ALIGNMENT);
        playersPanel.add(header);
        playersPanel.add(Box.createVerticalStrut(4));

        Player[] players = gameState.getPlayers();
        Player current = gameState.getCurrentPlayer();
        for (int i = 0; i < players.length; i++)
        {
            Player p = players[i];
            String spaceName = (p.getPosition() != null)
                ? p.getPosition().getName() : "None";
            StringBuilder tags = new StringBuilder();
            if (p.isBankrupt())
            {
                tags.append(" [BANKRUPT]");
            }
            else if (p.isInJail())
            {
                tags.append(" [JAIL ").append(p.getJailTurns()).append("/3]");
            }
            if (p.getGetOutOfJailCards() > 0)
            {
                tags.append(" [Free Card x").append(p.getGetOutOfJailCards()).append("]");
            }

            JPanel row = new JPanel(new BorderLayout(6, 0));
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.setOpaque(true);
            row.setBackground((p == current && !gameState.isGameOver())
                ? new Color(235, 243, 255) : Color.WHITE);
            row.setBorder(new EmptyBorder(4, 6, 4, 6));

            JLabel dot = new JLabel("P" + (i + 1));
            dot.setOpaque(true);
            dot.setBackground(PLAYER_COLORS[i % PLAYER_COLORS.length]);
            dot.setForeground(Color.WHITE);
            dot.setFont(new Font("SansSerif", Font.BOLD, 11));
            dot.setBorder(new EmptyBorder(2, 5, 2, 5));

            JLabel info = new JLabel("<html><b>" + p.getName() + "</b>: $"
                + p.getMoney() + " | Props: " + p.getOwnedProperties().size()
                + tags.toString() + "<br><font size='2' color='#555555'>"
                + spaceName + "</font></html>");
            info.setFont(new Font("SansSerif", Font.PLAIN, 12));

            row.add(dot, BorderLayout.WEST);
            row.add(info, BorderLayout.CENTER);
            playersPanel.add(row);
            playersPanel.add(Box.createVerticalStrut(3));
        }

        playersPanel.revalidate();
        playersPanel.repaint();
    }

    private int getPlayerIndex(Player target)
    {
        Player[] players = gameState.getPlayers();
        if (players == null || target == null)
        {
            return -1;
        }
        for (int i = 0; i < players.length; i++)
        {
            if (players[i] == target)
            {
                return i;
            }
        }
        return -1;
    }

    private void appendLog(String message)
    {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private Color getSpaceGroupColor(int index)
    {
        if (index == 1 || index == 3)
        {
            return new Color(139, 69, 19);
        }
        if (index == 6 || index == 8 || index == 9)
        {
            return new Color(116, 185, 255);
        }
        if (index == 11 || index == 13 || index == 14)
        {
            return new Color(214, 51, 132);
        }
        if (index == 16 || index == 18 || index == 19)
        {
            return new Color(253, 126, 20);
        }
        if (index == 21 || index == 23 || index == 24)
        {
            return new Color(220, 53, 69);
        }
        if (index == 26 || index == 27 || index == 29)
        {
            return new Color(241, 196, 15);
        }
        if (index == 31 || index == 32 || index == 34)
        {
            return new Color(25, 135, 84);
        }
        if (index == 37 || index == 39)
        {
            return new Color(26, 82, 168);
        }
        if (index == 5 || index == 15 || index == 25 || index == 35)
        {
            return new Color(60, 64, 67);
        }
        if (index == 12 || index == 28)
        {
            return new Color(108, 117, 125);
        }
        return null;
    }

    private String shortName(String name)
    {
        if (name == null)
        {
            return "";
        }
        String s = name.replace(" Avenue", " Ave")
            .replace(" Railroad", " RR")
            .replace("Community Chest", "Comm Chest")
            .replace("Jail / Just Visiting", "JAIL")
            .replace("Electric Company", "Electric")
            .replace("Water Works", "Water");
        return s;
    }

    private class BoardPanel extends JPanel
    {
        private static final long serialVersionUID = 1L;

        BoardPanel()
        {
            setBackground(BOARD_BG);
            setBorder(BorderFactory.createLineBorder(new Color(45, 70, 52), 2));
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            super.paintComponent(g);
            if (gameState == null || gameState.getBoard() == null
                || gameState.getBoard().getStartNode() == null)
            {
                return;
            }

            Graphics2D g2 = (Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight());
            int cell = size / 11;
            int boardPx = cell * 11;
            int offsetX = (getWidth() - boardPx) / 2;
            int offsetY = (getHeight() - boardPx) / 2;

            g2.setColor(BOARD_BG);
            g2.fillRect(offsetX, offsetY, boardPx, boardPx);

            drawCenterArea(g2, offsetX + cell, offsetY + cell, cell * 9, cell * 9);

            List<Space> spaces = collectSpaces();
            for (int i = 0; i < Math.min(40, spaces.size()); i++)
            {
                int[] rc = indexToGrid(i);
                int x = offsetX + rc[1] * cell;
                int y = offsetY + rc[0] * cell;
                drawTile(g2, spaces.get(i), i, x, y, cell);
            }
        }

        private List<Space> collectSpaces()
        {
            List<Space> list = new ArrayList<Space>();
            BoardNode node = gameState.getBoard().getStartNode();
            int count = gameState.getBoard().getSize();
            for (int i = 0; i < count && node != null; i++)
            {
                list.add(node.getSpace());
                node = node.getNext();
            }
            return list;
        }

        private int[] indexToGrid(int idx)
        {
            if (idx <= 10)
            {
                return new int[] { 10, 10 - idx };
            }
            if (idx <= 20)
            {
                return new int[] { 20 - idx, 0 };
            }
            if (idx <= 30)
            {
                return new int[] { 0, idx - 20 };
            }
            return new int[] { idx - 30, 10 };
        }

        private void drawTile(Graphics2D g2, Space space, int idx, int x, int y, int cell)
        {
            boolean isCorner = (idx % 10 == 0);
            Color bg = TILE_BG;
            if (isCorner)
            {
                bg = new Color(236, 244, 236);
            }
            else if ("CHANCE".equalsIgnoreCase(space.getEffect()))
            {
                bg = new Color(255, 245, 230);
            }
            else if ("COMMUNITY".equalsIgnoreCase(space.getEffect()))
            {
                bg = new Color(235, 246, 255);
            }
            else if ("TAX".equalsIgnoreCase(space.getEffect()))
            {
                bg = new Color(252, 238, 240);
            }

            g2.setColor(bg);
            g2.fillRect(x, y, cell, cell);

            Color strip = getSpaceGroupColor(idx);
            int stripH = Math.max(8, cell / 5);
            if (strip != null)
            {
                g2.setColor(strip);
                g2.fillRect(x + 1, y + 1, cell - 2, stripH);
            }

            Player current = gameState.getCurrentPlayer();
            boolean isCurrentTile = (current != null && space.equals(current.getPosition()));
            if (isCurrentTile)
            {
                g2.setColor(new Color(255, 193, 7));
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRect(x + 1, y + 1, cell - 3, cell - 3);
                g2.setStroke(new BasicStroke(1f));
            }
            else
            {
                g2.setColor(new Color(140, 150, 145));
                g2.drawRect(x, y, cell, cell);
            }

            if (space instanceof PropertySpace)
            {
                PropertySpace prop = (PropertySpace)space;
                if (prop.getOwner() != null)
                {
                    int ownerIdx = getPlayerIndex(prop.getOwner());
                    if (ownerIdx >= 0)
                    {
                        g2.setColor(PLAYER_COLORS[ownerIdx % PLAYER_COLORS.length]);
                        g2.fillRect(x + 2, y + cell - 6, cell - 4, 4);
                    }
                }
                int houses = prop.getHouses();
                if (houses == 5)
                {
                    g2.setColor(new Color(200, 30, 30));
                    g2.fillRect(x + cell - 14, y + 2, 11, stripH - 3);
                }
                else if (houses > 0)
                {
                    g2.setColor(new Color(25, 180, 75));
                    for (int h = 0; h < houses; h++)
                    {
                        g2.fillRect(x + 3 + h * 8, y + 2, 6, stripH - 3);
                    }
                }
            }

            g2.setColor(new Color(30, 35, 40));
            g2.setFont(new Font("SansSerif", isCorner ? Font.BOLD : Font.PLAIN,
                Math.max(8, cell / 7)));
            drawWrappedLabel(g2, shortName(space.getName()), x + 2,
                y + (strip != null ? stripH + 10 : 14), cell - 4);

            if (space instanceof PropertySpace)
            {
                PropertySpace prop = (PropertySpace)space;
                g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(8, cell / 7)));
                g2.setColor(new Color(65, 75, 85));
                String priceStr = "$" + prop.getCost();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(priceStr, x + (cell - fm.stringWidth(priceStr)) / 2,
                    y + cell - 9);
            }

            drawTokensOnTile(g2, space, x, y, cell);
        }

        private void drawWrappedLabel(Graphics2D g2, String text, int x, int startY, int maxW)
        {
            FontMetrics fm = g2.getFontMetrics();
            String[] words = text.split(" ");
            String line = "";
            int y = startY;
            int linesDrawn = 0;
            for (String w : words)
            {
                String candidate = line.isEmpty() ? w : (line + " " + w);
                if (fm.stringWidth(candidate) <= maxW)
                {
                    line = candidate;
                }
                else
                {
                    if (!line.isEmpty())
                    {
                        g2.drawString(line, x + (maxW - fm.stringWidth(line)) / 2, y);
                        y += fm.getHeight() - 2;
                        linesDrawn++;
                        if (linesDrawn >= 2)
                        {
                            return;
                        }
                    }
                    line = w;
                }
            }
            if (!line.isEmpty() && linesDrawn < 2)
            {
                g2.drawString(line, x + (maxW - fm.stringWidth(line)) / 2, y);
            }
        }

        private void drawTokensOnTile(Graphics2D g2, Space space, int x, int y, int cell)
        {
            Player[] players = gameState.getPlayers();
            if (players == null)
            {
                return;
            }
            List<Integer> here = new ArrayList<Integer>();
            for (int i = 0; i < players.length; i++)
            {
                if (!players[i].isBankrupt() && space.equals(players[i].getPosition()))
                {
                    here.add(i);
                }
            }
            int tokenSize = Math.max(12, cell / 4);
            for (int k = 0; k < here.size(); k++)
            {
                int pIdx = here.get(k);
                int tx = x + 4 + (k % 2) * (tokenSize + 3);
                int ty = y + cell / 2 - 2 + (k / 2) * (tokenSize + 2);
                g2.setColor(PLAYER_COLORS[pIdx % PLAYER_COLORS.length]);
                g2.fillOval(tx, ty, tokenSize, tokenSize);
                g2.setColor(Color.WHITE);
                g2.drawOval(tx, ty, tokenSize, tokenSize);
                g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(8, tokenSize - 4)));
                FontMetrics fm = g2.getFontMetrics();
                String num = String.valueOf(pIdx + 1);
                g2.drawString(num, tx + (tokenSize - fm.stringWidth(num)) / 2,
                    ty + (tokenSize + fm.getAscent()) / 2 - 2);
            }
        }

        private void drawCenterArea(Graphics2D g2, int x, int y, int w, int h)
        {
            g2.setColor(new Color(202, 226, 207));
            g2.fillRoundRect(x + 12, y + 12, w - 24, h - 24, 18, 18);

            g2.setColor(new Color(195, 35, 45));
            g2.fillRoundRect(x + w / 2 - 115, y + 38, 230, 52, 12, 12);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 30));
            FontMetrics fm = g2.getFontMetrics();
            String title = "JAVAPOLY";
            g2.drawString(title, x + (w - fm.stringWidth(title)) / 2, y + 75);

            int dieSize = 72;
            int dx = x + (w - dieSize) / 2;
            int dy = y + h / 2 - dieSize / 2;
            drawDieFace(g2, dx, dy, dieSize, lastRoll);

            g2.setColor(new Color(45, 70, 52));
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            String rollText = (lastRoll == 0) ? "Ready to Roll" : ("Last Roll: " + lastRoll);
            fm = g2.getFontMetrics();
            g2.drawString(rollText, x + (w - fm.stringWidth(rollText)) / 2,
                dy + dieSize + 24);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            String legend = "Green bars = Houses | Red bar = Hotel | Bottom strip = Owner";
            fm = g2.getFontMetrics();
            g2.drawString(legend, x + (w - fm.stringWidth(legend)) / 2, y + h - 26);
        }

        private void drawDieFace(Graphics2D g2, int x, int y, int size, int val)
        {
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, size, size, 14, 14);
            g2.setColor(new Color(40, 45, 50));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x, y, size, size, 14, 14);
            g2.setStroke(new BasicStroke(1f));

            if (val < 1 || val > 6)
            {
                g2.setFont(new Font("SansSerif", Font.BOLD, 28));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("?", x + (size - fm.stringWidth("?")) / 2,
                    y + (size + fm.getAscent()) / 2 - 4);
                return;
            }

            int r = 10;
            int left = x + size / 4 - r / 2;
            int mid = x + size / 2 - r / 2;
            int right = x + (3 * size) / 4 - r / 2;
            int top = y + size / 4 - r / 2;
            int center = y + size / 2 - r / 2;
            int bot = y + (3 * size) / 4 - r / 2;

            g2.setColor(new Color(30, 35, 40));
            if (val == 1 || val == 3 || val == 5)
            {
                g2.fillOval(mid, center, r, r);
            }
            if (val >= 2)
            {
                g2.fillOval(left, top, r, r);
                g2.fillOval(right, bot, r, r);
            }
            if (val >= 4)
            {
                g2.fillOval(right, top, r, r);
                g2.fillOval(left, bot, r, r);
            }
            if (val == 6)
            {
                g2.fillOval(left, center, r, r);
                g2.fillOval(right, center, r, r);
            }
        }
    }

    /**
     * Launches the Javapoly Swing GUI on the Event Dispatch Thread.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> {
            JavapolyGUI gui = new JavapolyGUI();
            gui.setVisible(true);
        });
    }
}
