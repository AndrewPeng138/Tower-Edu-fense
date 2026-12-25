# TOWER EDU-FENSE 
## Members: Brooktie Frogge, Andrew Peng, Owen McGann, Zachary Smith
### Mission Statement: To bring an enriching and educational twist to the long-established tower-defense genre. 
#### Problem Statement: 
Currently, many fun and engaging tower defense games exist that are played by millions of people across the globe. 
However, there is a major lack of these types of games that offer educational content and exercises for elementary school children, which is a demographic that already loves to play tower defense games. 
Children need more opportunities to enrich their early education while still being able to play a genre of video games that they know and love. 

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
