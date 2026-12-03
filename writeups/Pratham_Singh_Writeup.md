# Project 3 Individual Writeup - Pratham Singh

## What changed from the spec, and why?

A few small things changed once we actually started coding and combining everyone's files. Our spec had `EventSpace` and a separate `Main` class, but `CardSpace` was already in the repo so we just kept it and put `main` inside `GameController` instead of making another tiny file. We also kept two versions of `buyProperty` and `payRent` in `GameState` so Kyle's methods and the spec methods both worked, and added `getCost`, `getRent`, and `getHouseCost` in `PropertySpace`. Later on we added the jail methods, pass-GO money, tax spaces, and house building, and removed some old print statements and `GameView` calls that were accidentally left inside `Space`, `PropertySpace`, and `CardSpace`.

## What does "separation of concerns" mean to you after this project?

Before this project it just sounded like splitting code into different files so they look cleaner. Now it means each part only does its own job and does not mess with the other parts. Our model classes only handle the board, players, money, and card queues without printing anything or reading input. `GameView` only prints messages and reads input without storing game data, and `GameController` connects the two together.

## Where did keeping the model and view apart pay off?

It helped a ton when writing JUnit tests. Since `Queue`, `BoardState`, and `GameState` do not depend on `GameView` at all, I could test movement, rent, card draws, jail, taxes, and house building straight in JUnit without faking console input for everything. It also paid off when I added a simple Swing GUI (`JavapolyGUI`) on top of `GameState` at the end without having to edit a single model class, because all the game rules were already separate from the console view.

## What did adding your D4 feature reveal about your design, and what would you draw differently if you started over?

Adding the Jail and Get Out of Jail Free feature showed that our data structures were separated pretty well. We predicted in Deliverable 3 that `Queue`, `BoardNode`, and `PropertySpace` would not need to change for jail, and none of them did. Even `GameView` stayed the same because `GameController` just reused its existing prompt and message methods. If I started over, I would not check effect strings like `"GO_TO_JAIL"` or `"TAX"` with a bunch of if statements in `GameState`. Instead I would give spaces and cards their own clean way to run their effect, and put the 40-space board setup in its own helper class so `GameState` is not so long.

## Where did MVC feel like overhead, and how did you handle it?

It definitely felt like extra work for simple `y/n` choices like buying a property, paying $50 bail, or building a house. It would have been much faster to just put a `Scanner` right inside `GameState` or `PropertySpace`, which is actually what an early draft tried to do. Instead we had `GameState` return a boolean or throw an exception, and let `GameController` handle the retry loop and bad input. To keep it from getting messy, we just reused `getInput`, `showMessage`, and `showError` in `GameView` instead of making a new view method for every single prompt.

## How did your approach to using GenAI shift across all three projects?

On Projects 1 and 2 I mostly used AI after I was already stuck on a bug or error, and my prompts were pretty vague, so it gave me code that did not always match CS 2114's `student.TestCase` style. On Project 3 I used it more upfront and asked much more specific questions. For the scope and spec we used it to double check our MVC split and Big-O runtimes, and for Deliverable 3 I asked which classes our jail feature would have to touch so we could check our design first. By Deliverable 4 and the final build I mainly used it to brainstorm edge-case JUnit tests like interleaved `Queue` calls and bad inputs for jail bail, then edited the tests myself to fit our 40-space board and actual methods.
