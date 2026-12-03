package Javapoly;

import java.util.Random;

// -------------------------------------------------------------------------
/**
 * Coordinates player turns, dice rolls, transactions, and game progression
 * between GameState and GameView.
 * 
 * @author kvasallo
 * @version Nov 11, 2026
 */
public class GameController
{
    //~ Fields ................................................................
    private GameState gameState;
    private GameView gameView;
    private Random random;

    //~ Constructors ..........................................................
    /**
     * Creates a default controller with a new GameState, GameView, and Random.
     */
    public GameController()
    {
        this(new GameState(), new GameView(), new Random());
    }

    /**
     * Creates a controller with the given model, view, and random generator.
     *
     * @param gameState the model
     * @param gameView the view
     * @param random die generator
     */
    public GameController(GameState gameState, GameView gameView, Random random)
    {
        this.gameState = gameState;
        this.gameView = gameView;
        this.random = random;
    }

    //~Public  Methods ........................................................

    /**
     * Runs turns until one active player remains.
     */
    public void runGame()
    {
        startGame();
        while (!gameState.isGameOver())
        {
            String cmd = gameView.getInput("\n"
                + gameState.getCurrentPlayer().getName()
                + "'s turn. Press Enter or type 'roll' to roll die (or 'quit' to exit):");
            if (cmd == null || "quit".equalsIgnoreCase(cmd))
            {
                break;
            }
            if (!cmd.isEmpty() && !"roll".equalsIgnoreCase(cmd))
            {
                gameView.showError("Invalid command. Type 'roll' or 'quit'.");
                continue;
            }
            handleTurn();
            if (!gameState.isGameOver())
            {
                gameState.nextTurn();
            }
        }
        Player winner = gameState.getWinner();
        if (winner != null)
        {
            gameView.showMessage("Game Over! Winner: " + winner.getName()
                + " ($" + winner.getMoney() + ")");
        }
    }

    // ----------------------------------------------------------
    /**
     * Prompt for count, retry on invalid input.
     */
    public void startGame()
    {
        while (true)
        {
            String input = gameView.getInput("Enter number of players (2-4):");
            if (input == null)
            {
                gameView.showError("Input cannot be empty.");
                return;
            }
            if (input.isEmpty())
            {
                gameView.showError("Input cannot be empty.");
                continue;
            }
            try
            {
                int count = Integer.parseInt(input);
                gameState.startGame(count);
                gameView.showMessage("Started game with " + count + " players.");
                return;
            }
            catch (NumberFormatException e)
            {
                gameView.showError("Please enter a valid number (2-4).");
            }
            catch (IllegalArgumentException e)
            {
                gameView.showError(e.getMessage());
            }
        }
    }

    // ----------------------------------------------------------
    /**
     * Roll, move, resolve space and offer purchase.
     */
    public void handleTurn()
    {
        Player current = gameState.getCurrentPlayer();
        if (current.isInJail())
        {
            while (true)
            {
                String jailChoice = gameView.getInput(current.getName()
                    + " is in Jail. Pay $50 bail to leave now? (y/n):");
                if (jailChoice == null || "n".equalsIgnoreCase(jailChoice)
                    || "no".equalsIgnoreCase(jailChoice))
                {
                    boolean released = gameState.handleJailTurn(current, false);
                    if (released)
                    {
                        gameView.showMessage(current.getName()
                            + " is released from Jail!");
                        break;
                    }
                    gameView.showMessage(current.getName()
                        + " remains in Jail (Turn " + current.getJailTurns()
                        + "/3).");
                    updateView();
                    return;
                }
                else if ("y".equalsIgnoreCase(jailChoice)
                    || "yes".equalsIgnoreCase(jailChoice))
                {
                    try
                    {
                        gameState.handleJailTurn(current, true);
                        gameView.showMessage(current.getName()
                            + " paid $50 bail and left Jail!");
                        break;
                    }
                    catch (IllegalArgumentException e)
                    {
                        gameView.showError(e.getMessage());
                        boolean released = gameState.handleJailTurn(current, false);
                        if (!released)
                        {
                            updateView();
                            return;
                        }
                        break;
                    }
                }
                else
                {
                    gameView.showError("Invalid option. Enter y or n.");
                }
            }
        }
        int roll = rollDie();
        Space landed = gameState.moveCurrentPlayer(roll);
        gameView.showMessage(current.getName() + " rolled " + roll
            + " and landed on " + landed.getName());
        if (current.isInJail())
        {
            gameView.showMessage(current.getName() + " was sent to Jail!");
            updateView();
            return;
        }

        if (landed instanceof PropertySpace)
        {
            PropertySpace prop = (PropertySpace)landed;
            if (prop.getOwner() == null)
            {
                if (current.getMoney() >= prop.getCost())
                {
                    while (true)
                    {
                        String choice = gameView.getInput("Buy " + prop.getName()
                            + " for $" + prop.getCost() + "? (y/n):");
                        if (choice == null || "n".equalsIgnoreCase(choice)
                            || "no".equalsIgnoreCase(choice))
                        {
                            gameView.showMessage(current.getName()
                                + " declined to buy " + prop.getName() + ".");
                            break;
                        }
                        else if ("y".equalsIgnoreCase(choice)
                            || "yes".equalsIgnoreCase(choice))
                        {
                            if (gameState.buyProperty(prop))
                            {
                                gameView.showMessage(current.getName()
                                    + " bought " + prop.getName() + " for $"
                                    + prop.getCost() + ".");
                            }
                            break;
                        }
                        else
                        {
                            gameView.showError("Invalid option. Enter y or n.");
                        }
                    }
                }
                else
                {
                    gameView.showMessage(current.getName()
                        + " cannot afford " + prop.getName() + " ($"
                        + prop.getCost() + ").");
                }
            }
            else if (prop.getOwner() != current)
            {
                Player owner = prop.getOwner();
                int rent = prop.getRent();
                gameState.payRent(prop);
                gameView.showMessage(current.getName() + " paid $" + rent
                    + " rent to " + owner.getName() + ".");
                if (current.isBankrupt())
                {
                    gameView.showMessage(current.getName() + " is bankrupt!");
                }
            }
            else if (prop.getHouses() < 5 && current.getMoney() >= prop.getHouseCost())
            {
                String label = (prop.getHouses() == 4) ? "a hotel" : "a house";
                while (true)
                {
                    String choice = gameView.getInput("Build " + label + " on "
                        + prop.getName() + " for $" + prop.getHouseCost() + "? (y/n):");
                    if (choice == null || "n".equalsIgnoreCase(choice)
                        || "no".equalsIgnoreCase(choice))
                    {
                        break;
                    }
                    else if ("y".equalsIgnoreCase(choice)
                        || "yes".equalsIgnoreCase(choice))
                    {
                        if (gameState.buildHouse(prop))
                        {
                            gameView.showMessage(current.getName() + " built "
                                + label + " on " + prop.getName()
                                + " (New rent: $" + prop.getRent() + ").");
                        }
                        break;
                    }
                    else
                    {
                        gameView.showError("Invalid option. Enter y or n.");
                    }
                }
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
                gameView.showMessage("Card drawn: " + card.getDescription());
                if (current.isBankrupt())
                {
                    gameView.showMessage(current.getName() + " is bankrupt!");
                }
            }
            catch (IllegalStateException e)
            {
                gameView.showError(e.getMessage());
            }
        }
        else if ("TAX".equalsIgnoreCase(landed.getEffect()))
        {
            int tax = gameState.payTax(landed);
            gameView.showMessage(current.getName() + " paid $" + tax
                + " for " + landed.getName() + ".");
            if (current.isBankrupt())
            {
                gameView.showMessage(current.getName() + " is bankrupt!");
            }
        }
        updateView();
    }

    // ----------------------------------------------------------
    /**
     * Return random value as would be received from rolling two six-sided die.
     *
     * @return random value as would be received from rolling two six-sided die
     */
    public int rollDie()
    {
        return random.nextInt(6) + random.nextInt(6) + 2;
    }

    // ----------------------------------------------------------
    /**
     * Pass current status/results to GameView.
     */
    public void updateView()
    {
        Player current = gameState.getCurrentPlayer();
        Space pos = current.getPosition();
        String spaceName = (pos != null) ? pos.getName() : "None";
        gameView.showPlayerStatus(current.getName(),
            gameState.getPlayerBalance(current), spaceName);
        Player[] players = gameState.getPlayers();
        String[] lines = new String[players.length];
        for (int i = 0; i < players.length; i++)
        {
            Player p = players[i];
            String pSpace = (p.getPosition() != null)
                ? p.getPosition().getName() : "None";
            String status = p.isBankrupt() ? " [BANKRUPT]"
                : (p.isInJail() ? " [IN JAIL]" : "");
            lines[i] = p.getName() + ": $" + gameState.getPlayerBalance(p)
                + " at " + pSpace + " (Properties: "
                + p.getOwnedProperties().size() + ")" + status;
        }
        gameView.showAllPlayers(lines);
    }

    /**
     * Entry point to run the game.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args)
    {
        GameController controller = new GameController();
        controller.runGame();
    }
}
