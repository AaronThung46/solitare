# Java Swing Solitaire (Klondike)

A fully functional, visually polished Klondike Solitaire game implemented in Java using the Swing framework. This application is self-contained and utilizes custom Java 2D graphics for rendering cards.

## Features

- **Standard Klondike Rules**: Build foundations by suit from Ace to King; build tableau piles by alternating colors in descending order.
- **Custom Graphics**: Cards are rendered procedurally with high-quality shapes and typography—no external image assets required.
- **Drag-and-Drop Interaction**: Fluid mouse controls for moving single cards or entire stacks between piles.
- **Game Management**: A menu bar allows for starting a new game or exiting the application.
- **Victory Detection**: Automatic detection and notification when the game is won.

## Project Structure

The project follows a Model-View-Controller (MVC) inspired architecture:

### 1. Model (`com.solitaire.model`)
*   **`Card.java`**: The basic unit, storing suit, rank, and face-up state.
*   **`Suit.java` & `Rank.java`**: Enumerations defining the attributes of playing cards.
*   **`Deck.java`**: Manages a standard 52-card deck and shuffling logic.
*   **`Pile.java` (Abstract)**: The base class for all card stacks, defining common behaviors like adding/removing cards.
    *   **`StockPile.java`**: The draw pile.
    *   **`WastePile.java`**: Cards drawn from stock.
    *   **`FoundationPile.java`**: The four goal piles (Hearts, Diamonds, Clubs, Spades).
    *   **`TableauPile.java`**: The seven main play columns.
*   **`GameModel.java`**: The brain of the game. It manages state transitions, move validation, and game initialization.

### 2. UI/View (`com.solitaire.ui`)
*   **`GamePanel.java`**: The primary game board. It handles the rendering loop and captures user input (mouse clicks and drags).
*   **`CardRenderer.java`**: A dedicated utility that uses `Graphics2D` to draw the cards, including suit symbols (Hearts, Diamonds, etc.) and shadows.

### 3. Controller/Entry Point
*   **`MainFrame.java`**: The top-level `JFrame` that initializes the `GameModel` and `GamePanel`, and provides the application menu.

## How the Program Works

### 1. Initialization
When the application starts, `GameModel` creates a new `Deck`, shuffles it, and deals cards to the seven `TableauPiles`. The top card of each tableau pile is flipped face-up. Remaining cards are placed in the `StockPile`.

### 2. Interaction Loop
*   **Drawing**: Clicking the `StockPile` moves one card to the `WastePile`. If the stock is empty, clicking it recycles the `WastePile` back into the stock.
*   **Moving Cards**: The user can press the mouse on a face-up card to begin a drag.
    *   If dragging from a **Tableau**, the program allows picking up a stack of cards.
    *   On release, the `GamePanel` queries the `GameModel` to check if the drop location is a valid `TableauPile` or `FoundationPile` according to solitaire rules.
*   **Auto-Flip**: When a card is moved away from a `TableauPile`, the program automatically flips the new top card face-up if it was previously face-down.

### 3. Rendering
The `GamePanel` uses a `paintComponent` override. Every time a move occurs or a card is dragged, `repaint()` is called. The `CardRenderer` is used to draw each pile in its specific location, handling the visual stacking offset for the tableau.

## How to Build and Run

### Prerequisites
- Java Development Kit (JDK) 8 or higher.

### Compilation
From the project root directory, run:
```bash
javac -d bin src/main/java/com/solitaire/model/*.java src/main/java/com/solitaire/ui/*.java src/main/java/com/solitaire/MainFrame.java
```

### Execution
Run the compiled class:
```bash
java -cp bin com.solitaire.MainFrame
```

## Repository Interaction
The repository contains the source code organized in a standard Java package structure (`src/main/java`). It is designed to be easily imported into any IDE (IntelliJ, Eclipse, VS Code) as a standard Java project. No external dependencies or build tools (like Maven/Gradle) are strictly required, though they can be easily added.
