# OXO: Noughts and Crosses

A game engine and interface for playing noughts and crosses games, including win detection, board dimension modification and win threshold modification. Written in Java, using Maven framework and the Model–View–Controller (MVC) architectural pattern.

<p align="center">
<img src="https://github.com/drpollylang/OXO/blob/main/assets/demos/oxo_3x3_stalemate.gif" alt="" style="height:75vh;">
</p>

## Installation and Setup

### Installing JDK

You can use [this guide](https://www.geeksforgeeks.org/installation-guide/download-and-install-jdk-on-windows-mac-and-linux/) to install the JDK on Windows, Max or Linux.

1. Download the JDK installer file [from Oracle](https://www.oracle.com/uk/java/technologies/downloads/) - select the appropriate version and OS
2. On Windows/macOS, double click the file to begin the installer. Make a note of the location/path it is installed at.
3. On Linux, install via the command line package installer: `sudo apt install openjdk-xxx-jdk` or extract the `.tar.gz` file

To check the version: `java -version`

To check the path the JDK is installed at: `which java` (on Windows) or `cd / | find . -name 'javac'`


### Setting up JAVA_HOME and PATH environment variables

Ensure that you have JDK installed and that the JAVA_HOME environment variable points to the JDK installation directory. Next, ensure that the PATH environment variable lists the JDK installation directory.

#### On Windows

JAVA_HOME: can set this variable using system settings at *System Properties -> Advanced -> Environment Variables.* OR on the command line:
```
set JAVA_HOME=C:\Program Files\Java\jdk-17
```

PATH - can set this variable using system settings at *System Properties -> Advanced -> Environment Variables.* OR on the command line:
```
set PATH=C:\Program Files\Java\jdk-17\bin
```

#### On Linux

```
export JAVA_HOME=<path_to_jdk>

export PATH=$JAVA_HOME/bin:$PATH
```

### In VS Code

1. Install the `Java` and `Maven for Java` extensions
2. Open the repository
3. At the bottom of the left-hand navigation panel, select the `MAVEN` dropdown and right-click the `cw-oxo` directory. Within the option `Run Maven commands`, run `clean`, and then either `compile` then `test` or `test-compile` (to do both at once)
4. Alternatively, open a terminal and run the below commands in the terminal. 
5. Navigate to cw-oxo > src > main > java > edu > uob > OXOGame.java. Right-click this file and select `Run Project Without Debugging`. Upon doing this, a popup window displaying the OXO game should open automatically, and you may begin playing!  


### Compiling and testing project on the command line

To compile and run the tests (ensure everything is working correctly), run the following on the command line:

```
./cw-oxo/mvnw clean compile test
```

## Usage

Navigate to cw-oxo > src > main > java > edu > uob > OXOGame.java. Right-click this file and select `Run Project Without Debugging`. Upon doing this, a popup window displaying the OXO game should open automatically, and you may begin playing!

<p align="center">
<img src="https://github.com/drpollylang/OXO/blob/main/assets/demos/oxo_3x3_win.gif" alt="" style="height:75vh;">
</p>


### How to Play

- Player X always takes the first move
- Each player types the coordinates of the position they wish to take into the bottom bar, for example, type `b2` to take the cell labelled `b2`.
- If one player wins, or if every cell in the grid is occupied with no winner (stalemate), the game will end with a message at the bottom indicating the game's outcome
- To clear the board and start a new game, press the `Esc` button.
- The player can increase the number of rows or columns on the board by clicking either the row names (a, b, c, ...) or the columns names (1, 2, 3, ...). The player can decrease the number of rows or columns on the board by right-clicking the row or column names respectively. 
- The player can increase the win threshold (e.g. if the board has been increased to a 4x4 board from the default 3x3, the win threshold will remain 3 unless the player increases it to 4) by pressing the `+` button on their keyboard. Alternatively, the player can decrease the win threshold by pressing the `-` button.

<p align="center">
<img src="https://github.com/drpollylang/OXO/blob/main/assets/demos/oxo_change_board_dimensions.gif" alt="" style="height:75vh;">
</p>

<p align="center">
<img src="https://github.com/drpollylang/OXO/blob/main/assets/demos/oxo_play4x4_winthresh4.gif" alt="" style="height:75vh;">
</p>
