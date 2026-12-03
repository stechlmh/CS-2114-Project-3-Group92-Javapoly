# CS-2114-Project-3-Group92-Javapoly

Javapoly is a console Monopoly-style game for 2-4 players built using a circular singly linked list (`BoardState` / `BoardNode`) for the 40-space board and singly linked FIFO queues (`Queue<EventCard>`) for the Chance and Community Chest card decks.

## Team

- Maple
- Kyle
- Pratham Singh
- Thomas

## How to Compile and Run the Program and Tests

All source and test files are in `src/Javapoly` under the `Javapoly` package.

To compile and run the Swing GUI (recommended for demo):
- In Eclipse or VS Code: right-click `src/Javapoly/JavapolyGUI.java` and select **Run As > Java Application**.
- From the command line (macOS/Linux):

    javac -d bin $(ls src/Javapoly/*.java | grep -v "Test\.java")
    java -cp bin Javapoly.JavapolyGUI

To compile and run the console version through the controller and view:
- In Eclipse or VS Code: right-click `src/Javapoly/GameController.java` and select **Run As > Java Application**.
- From the command line (macOS/Linux):

    javac -d bin $(ls src/Javapoly/*.java | grep -v "Test\.java")
    java -cp bin Javapoly.GameController

To compile and run the JUnit tests (which exercise the Queue-backed model independently of the view):
- In Eclipse or VS Code (with `CS2-Support` / `student.jar` on the build path): right-click `src/Javapoly/QueueTest.java`, `src/Javapoly/BoardStateTest.java`, `src/Javapoly/GameStateTest.java`, `src/Javapoly/GameControllerTest.java`, or `src/Javapoly/LinkedChainTest.java` and select **Run As > JUnit Test**.
- From the command line:

    javac -cp path/to/student.jar -d bin src/Javapoly/*.java
    java -cp bin:path/to/student.jar junit.textui.TestRunner Javapoly.QueueTest
    java -cp bin:path/to/student.jar junit.textui.TestRunner Javapoly.BoardStateTest
    java -cp bin:path/to/student.jar junit.textui.TestRunner Javapoly.GameStateTest
    java -cp bin:path/to/student.jar junit.textui.TestRunner Javapoly.GameControllerTest
    java -cp bin:path/to/student.jar junit.textui.TestRunner Javapoly.LinkedChainTest

## Implemented Features

- **MVP:** 2-4 player turn loop, 1-6 die rolls, 40-space circular singly linked board (`BoardState`), +$200 pass-GO bonus, buying unowned properties, paying rent, Income Tax ($200) and Luxury Tax ($100) deductions, Chance and Community Chest FIFO `Queue<EventCard>` decks, bankruptcy cleanup, and winner detection.
- **Deliverable 4 Change Feature (Jail & "Get Out of Jail Free" System):** Players move to `Jail / Just Visiting` when landing on `Go To Jail` or drawing the Chance `"Go to Jail"` card. On a jailed turn, the player can pay $50 bail, automatically consume a held `"Get Out of Jail Free"` card drawn from Community Chest, or wait up to 3 turns for release.
- **Stretch Goals Completed:**
  - Jail & "Get Out of Jail Free" card system.
  - Property Development System (building up to 4 houses and a hotel at level 5 on owned properties, scaling rent automatically through `PropertySpace`).
- **Stretch Goals Dropped:** Dynamic Disaster Events and Player-to-Player Trading/Auctions.

## Reflection

How our design absorbed the Deliverable 4 change feature and final build updates:

- **Classes actually touched for the Jail change feature vs. our Deliverable 3 prediction:**
  - *Touched:* `Player` (`inJail`, `jailTurns`, `getOutOfJailCards` and accessors), `BoardState` (`getSpaceByName(String)` and pass-GO $200 bonus), `GameState` (`sendToJail(Player)`, `handleJailTurn(Player, boolean)`, and jail card/space checks), and `GameController` (jailed turn prompt and bad-input handling in `handleTurn()`).
  - *Unchanged for Jail:* Every class predicted to stay unchanged in Deliverable 3 (`Queue`, `BoardNode`, and `PropertySpace`, plus `LinkedChain`, `Space`, `CardSpace`, and `EventCard`) needed zero edits for the Jail feature. `GameView` also did not need a jail-specific method because `GameController` reused `getInput`, `showMessage`, and `showError`.
- **Model / View separation:** None of the model classes reference `GameView`, `GameController`, `Scanner`, or `System.out`. We removed the remaining `System.out.println` from `Space.triggerEffect` for the final build so all console output goes strictly through `GameView`. `GameView` stores no copy of model state.
- **Final build additions:** Completed `payTax` for Income Tax ($200) and Luxury Tax ($100), wired `buildHouse` and house/hotel rent scaling in `PropertySpace`, `GameState`, and `GameController`, and connected `GameView.showPlayerStatus` and `GameView.showAllPlayers` in `GameController.updateView()`.
- **What would make future changes cheaper:** Replacing string checks on space effect tags and card descriptions (`"GO_TO_JAIL"`, `"TAX"`, `"go to jail"`) with a polymorphic `applyEffect(GameState, Player)` method or an enum of effect types would allow adding new spaces and cards without adding new branches to `GameState`.

## Individual Writeups

- Pratham Singh: `writeups/Pratham_Singh_Writeup.md`

## 3-Minute Lightning Demo Plan

- **0:00-0:35 (Setup & Bad-Input Survival):** Run `GameController.main`, test invalid player counts (`""`, `"abc"`, `1`, `5`) to show safe re-prompting, then start a 2-player game at `GO` with $1500 each.
- **0:35-1:25 (Circular Board, Queue Deck & Stretch Goals):** Move across `BoardState`, buy a `PropertySpace`, show rent payment, build a house to scale rent, land on a Tax space, and draw from `Chance` / `Community Chest` to show FIFO cycling in `Queue<EventCard>`.
- **1:25-2:25 (Deliverable 4 Change Feature - Jail System):** Trigger `Go To Jail` (space or Chance card) so `sendToJail` moves the player via `BoardState.getSpaceByName`. Show invalid jail input recovery (`"maybe"`), declining bail (`Turn 1/3`), and paying $50 bail or using a `"Get Out of Jail Free"` card.
- **2:25-3:00 (Pass-GO, Bankruptcy & JUnit Suite):** Show passing `GO` (+$200), bankruptcy resetting properties and declaring a winner, and all 5 JUnit test suites passing with 100% coverage.

## Attribution

| File | Who | How |
| --- | --- | --- |
| LinkedChain.java | CS 2114 Staff / Maple | Given starter file, moved to `Javapoly` package |
| LinkedChainTest.java | Maple | wrote |
| Space.java | Maple, Pratham Singh | Maple wrote class; Pratham removed console print from `triggerEffect` for clean MVC separation |
| PropertySpace.java | Maple, Pratham Singh | Maple wrote class and rent array; Pratham added spec getters (`getCost`, `getRent`, `getHouseCost`), scaling rent tiers, and decoupled from `GameView` |
| CardSpace.java | Maple, Pratham Singh | Maple created; Pratham revised to use `Queue<EventCard>` without `GameView` calls |
| Event.java | Maple | created skeleton |
| EventCard.java | Pratham Singh | wrote from spec, GenAI-assisted |
| Queue.java | Pratham Singh | wrote, GenAI-assisted |
| QueueTest.java | Pratham Singh | wrote and added interleaved enqueue/dequeue order tests, GenAI-assisted |
| BoardNode.java | Pratham Singh | wrote, GenAI-assisted |
| BoardState.java | Pratham Singh | wrote and added pass-GO $200 logic and `getSpaceByName`, GenAI-assisted |
| BoardStateTest.java | Pratham Singh | wrote and added pass-GO and `getSpaceByName` normal/bad-input tests, GenAI-assisted |
| Player.java | Pratham Singh | wrote and added D4 jail state fields and methods, GenAI-assisted |
| GameState.java | Kyle, Pratham Singh | Kyle wrote core structure and 40-space board; Pratham added D4 jail methods (`sendToJail`, `handleJailTurn`), `payTax`, and `buildHouse`, GenAI-assisted |
| GameStateTest.java | Pratham Singh | wrote and added normal/bad-input tests for D4 jail, tax spaces, and house building, GenAI-assisted |
| GameController.java | Kyle, Pratham Singh | Kyle wrote class structure; Pratham wired turn loop, jail bail prompts, tax/house prompts, `GameView` summaries, and bad-input handling, GenAI-assisted |
| GameControllerTest.java | Pratham Singh | wrote and added tests for turns, jail flow, tax spaces, house/hotel building, and view methods, GenAI-assisted |
| GameView.java | Thomas, Maple, Pratham Singh | Thomas & Maple designed and expanded view display methods; Pratham implemented `Scanner` console methods |
| JavapolyGUI.java | Pratham Singh | wrote Swing GUI board, player standings, action buttons, and event log connected to `GameState` |
| writeups/Pratham_Singh_Writeup.md | Pratham Singh | wrote individual final reflection |

GenAI: We used ChatGPT during the scope and specification phases to review our MVC boundaries, method signatures, and Big-O complexities. For Deliverable 3, Deliverable 4, and the final build, we used AI to verify which classes our Jail change feature would touch across the model/view line, brainstorm edge-case JUnit tests (including interleaved enqueue/dequeue order on `Queue`, `getSpaceByName`, `sendToJail`, `handleJailTurn`, `payTax`, and `buildHouse` bad-input cases), and double-check branch coverage. We reviewed and ran all code and tests ourselves to verify they match our class contracts.
