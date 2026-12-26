# TOWER EDU-FENSE 
## Members: Brooktie Frogge, Andrew Peng, Owen McGann, Zachary Smith
### Mission Statement: To bring an enriching and educational twist to the long-established tower-defense genre. 
#### Problem Statement: 
Currently, many fun and engaging tower defense games exist that are played by millions of people across the globe. 
However, there is a major lack of these types of games that offer educational content and exercises for elementary school children, which is a demographic that already loves to play tower defense games. 
Children need more opportunities to enrich their early education while still being able to play a genre of video games that they know and love. 

# How to play
![A game on the Medium map, with bugs on the path and towers firing at them](Images/Screenshot.png)

Answer questions to earn money, and spend it on towers that stop the bugs before they cross the map. Survive all 20 waves to win.

1. Click Play, pick a subject (Math, Geography or Chemistry), then pick a map from Easy to Expert.
2. You start with $500. Click a tower on the right, then click a grass tile to place it.
3. Type your answer to the question on the left and press Enter. Capital letters don't matter.
   * A correct answer earns $500.
   * A wrong answer shows the right one and makes you wait about 5 seconds.
4. You have 100 health, and every bug that gets across takes 10. At 0, you lose.
5. You get 10 seconds before each wave. Click Start Now to skip the wait and earn $50 for each second left.

| Tower | Cost | Damage per shot | Shots per second |
|---|---|---|---|
| Cannon | $500 | 25 | 1 |
| Boat (water only, not on Easy) | $1500 | 50 | 2 |
| Flame | $2000 | 50 | about 3 |
| Mortar | $3000 | 150 | 2 |
| Lightning | $4500 | 30 | about 10 |
| BUGM3LT3R | $10000 | 400 | about 10 |

Every tower can reach the whole map and shoots at the bug closest to it. The harder maps have shorter paths, so the bugs get across faster.

The speaker button on the main menu changes the music volume.

# How to run our game
You need Java 21 or newer (JDK) and an internet connection the first time you run it. There is no database server or login to set up.

1. Clone the project:
   ```
   git clone https://github.com/AndrewPeng138/Tower-Edu-fense.git
   cd Tower-Edu-fense
   ```
2. Run it:
   * Windows: `.\mvnw.cmd compile exec:java`
   * Mac or Linux: `sh mvnw compile exec:java`

Have fun and learn lots!!

### Running it from an editor
Open the `Tower-Edu-fense` folder, wait for the Maven project to finish loading, then run `src/Main.java`.
* VS Code needs the "Extension Pack for Java" extension.
* IntelliJ works as it is. If it asks for an SDK, choose Java 21 or newer.

### Questions and saved answers
The first launch creates a file called `tower_edufense.db` in the project folder and fills it with the questions from the `questions` folder. Your answers are saved there too, and only on your computer.
* To start fresh, or to pick up edited questions, delete `tower_edufense.db` and run the game again. This also deletes your saved answers.
* If you only added new questions, run `src/InsertQuestions.java` instead to keep your saved answers.

### Running the tests
* Windows: `.\mvnw.cmd test`
* Mac or Linux: `sh mvnw test`

The tests open some game windows and play music for a moment.
