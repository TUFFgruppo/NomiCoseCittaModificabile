# Nomi Cose Città — the GUI client that talks to the server

The project has three programs:

| Program | File | Graphics |
|---|---|---|
| Server | `src/Server.java` | no |
| GUI client | `src/Main.java` | yes, the two merged screens |
| Console client | `src/Client.java` | no, yours |

`Client.java` and `Thread_Functions/Client_handler.java` are copies of
[the repository](https://github.com/TUFFgruppo/NomiCoseCittaModificabile), with no
change. `Server.java` comes from the same place, with the two fixes below and many
comments. The server never opens a window.

## The two screens

**Screen 1 — `StartPage.java`** (from the repository file `tremeu1`)
Title `Nomi Cose Citta'`, the `lightblue` background, the `ENTRA` button, plus the
three fields the connection needs: IP, port, number of players.

**Screen 2 — `GamePage.java`** (from the repository file `schermata 2`)
Title ` LOBBY ` and the `PREMI PER AVVIARE` button. The same screen then shows the
letter, the 6 questions with text fields, the results with a vote box for each
answer, and the final ranking.

`Main.java` holds one window and switches between the two screens. `ClientConnection.java`
is the socket.

## What happens, step by step

| Step | What you see | What the code sends or gets |
|---|---|---|
| 1 | screen 1 | you write IP, port, players, then `ENTRA` |
| 2 | screen 2, `PREMI PER AVVIARE` opens | the server sent `[Sei il primo player a joinare]` |
| 3 | `Lobby aperta per 2 giocatori` | the first player sends the number of players |
| 4 | `Giocatori connessi: 2` | the server sends the count |
| 5 | the game area opens | the server sent `[Chiudi la lobby idiota]` |
| 6 | `Lettera: I` | the server sent one letter |
| 7 | the 6 questions fill in | the server sent `0Nomi` ... `5Persone famose` |
| 8 | `INVIA RISPOSTE` opens | all 6 questions are on screen |
| 9 | `Risposte inviate` | the client sends `Roma~Penne~Milano~...` |
| 10 | `Un giocatore ha finito` | the server sent `[Un client ha risposto a tutte le domande]` |
| 11 | `RISULTATI` with vote boxes | the server sent all the answers |
| 12 | `INVIA GIUDIZI` | the client sends `001~101~011~...` |
| 13 | `CLASSIFICA` | the server sent `[Tutti i client hanno dato...]` and then the ranking |

The first player also has the number of players on screen 1. The other players
leave that field alone: the server only reads it from the first player.

## How to run on Windows

1. Install JDK 17 or 21. Check with `java -version`.
2. Compile once:

```
build.bat
```

3. Start the server in one window:

```
run-server.bat
```

It prints `[Server starting on Address 192.168.1.10:7777]`. Note that IP.

4. Start a GUI client in a second window:

```
run-client.bat
```

5. Write the IP, keep port `7777`, write the number of players (only the first
   player), click `ENTRA`, then `PREMI PER AVVIARE`.
6. Start the second client the same way. When the count is reached the game
   starts alone.

For the console client, use `java -cp out Client`.

## The two fixes in `Server.java`

Your `Server.java` is no longer a copy: it has two fixes and many comments. The
old file is in `original/Server.java`, so you can compare them.

**1. The vote string.** Before, the server wanted a string of exactly 23
characters. That is right for one player (6 votes × 3 digits + 5 `~`), but wrong
for two players (12 votes, 47 characters), so the votes were thrown away and the
ranking never came. Now the length and the number of votes are computed from the
number of players, and every vote is checked before it is used.

**2. The answer window.** Before, the server slept one second after the first
answer and then read everybody. Now it waits up to 10 seconds and looks at all
the players every 100 milliseconds. A player that does not answer in time gets
`-` for its six answers, so the rest of the game still works.

A third small change: the empty loop at the end of the file now sleeps one
second for each round, so the server does not use the whole CPU after the game.

## Test with the real server

I ran the real `Server` with two headless clients that use the same
`ClientConnection` class as the GUI. No windows.

- **2 players, the second one answers 4 seconds late:** the results string has
the answers of both players, `0Roma~1Penne~...~0Roma~1Penne~...`, and both clients
get the ranking `0~0~0~0`.
- **1 player:** the whole game, and the ranking `0`.

The GUI sends its answers again every 0.3 seconds, and if the first player
finishes before you press `INVIA RISPOSTE`, it sends what you typed, with `-` in
the empty fields, so the server always gets six answers.

## Files

```
nomicosecitta/
  src/
    Server.java                   yours, with the two fixes and many comments
    Client.java                   yours, unchanged
    Thread_Functions/Client_handler.java   yours, unchanged
    Main.java                     one window, the message logic
    StartPage.java                screen 1
    GamePage.java                 screen 2, game, votes, ranking
    ClientConnection.java         socket, 4-digit length prefix
  original/                       your raw files, unchanged
  .vscode/                        run buttons for Visual Studio Code
  lib/                            JavaFX 21 jars for Windows
  build.bat / run-server.bat / run-client.bat
  build.sh / run-server.sh / run-client.sh
```

## Rules from the server code

- 6 questions, one answer each. 10 players maximum.
- An answer cannot contain `~`, `[` or `]`.
- The server listens on the IP of its own PC, not on `127.0.0.1`. Use the IP it prints.

## Errors and their causes

| Message | Cause | Fix |
|---|---|---|
| `Connessione fallita: Connection refused` | server not running, or wrong IP | start `run-server.bat`, use the IP it prints |
| `JavaFX runtime components are missing` | started without the JavaFX flags | use `run-client.bat` |
| `BindException` in the server | port 7777 in use | close the other server |
| `javac not found` | JDK not on PATH | install JDK 17 or 21 |
| the ranking never appears, 2 or more players | fixed: the vote check is now computed from the number of players |
