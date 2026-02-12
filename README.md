# Java Reversi (Othello)

A modern, robust implementation of the classic board game Reversi (also known as Othello) built with Java Swing.
This project features a polished 3D-style graphics, dynamic theming, and a clean MVC architecture.

![Gameplay](screenshots/gameplay.png)

## Features

### Gameplay
* **Classic rules:** full implementation of reversi rules, including valid move highlighting and turn passing.
* **Single player vs CPU:** challenge a CPU opponent choosing between a noob, average or pro one.
* **Multiplayer:** play against a friend.
* **Score tracking:** real-time score updates and player-centric winner announcements.

### Visuals and GUI
* **Custom rendering:** high quality 3D disc rendering using `Graphics2D` gradients and anti-aliasing (no image assets required).
* **Personalized board frame:** switch between a classic wooden look or a modern metal one.
* **Personalized themes:** an elegant velvet look that comes in three colors (green, red, blue).
* **Procedural textures:** buttons feature a procedurally generated marble texture that remains consistent per instance.
* **Animations**: interactive hover effects and visual/sound feedback for valid moves.

### Technical highlights
* **MVC architecture:** strict separation of concerns.
  * **Model:** `Board`, `GameRules`, `SimpleCpu` (logic only).
  * **View:** `BoardPanel`, `ScoreBoardPanel` (rendering only).
  * **Controller:** `GameFrame` manages navigation and state flow.
* **Design patterns:**
  * **Singleton:** manages `GameSettings` to ensure global access to themes and rules.
  * **Strategy:** the CPU logic is decoupled, allowing for easy addition of harder difficulty algorithms.
  * **Flyweight:** optimized rendering by reusing `Color` and `Font` objects via `UIConstants`.
* **Thread safety:** all UI updates are dispatched correctly to the Swing Event Dispatch Thread (EDT).

## Screenshots

|           Main menu           |               Settings                |
|:-----------------------------:|:-------------------------------------:|
| ![Menu](screenshots/menu.png) | ![Settings](screenshots/settings.png) |
|        **Wood theme**         |            **Metal theme**            |
| ![Wood](screenshots/wood.png) |    ![Metal](screenshots/metal.png)    |

## How to run

### Prerequisites
* Java Development Kit (JDK) 8 or higher.

### Steps
1.  Clone the repository:
    ```bash
    git clone [https://github.com/Eleskaya/Reversi.git](https://github.com/Eleskaya/Reversi.git)
    ```
2.  Navigate to the project directory.
3.  Compile and run:
    ```bash
    # Create the output directory
    mkdir -p bin
    
    # Compile the sources
    javac -d bin -sourcepath src src/main.GameMain.java
    
    # Run the game
    java -cp bin main.GameMain
    ```
    *(Or simply open the project in Intellij IDEA and run `main.GameMain`)*

## Project structure

```text
src/
├── main/           # Application entry point
├── model/          # Game logic (board, rules, cpu)
├── ui/             # Reusable UI components (buttons, panels, constants)
└── screens/        # Full-screen views (menu, settings, help)
```

