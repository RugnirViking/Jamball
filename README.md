# ⚾ Java Baseball Simulator

A lightweight, terminal-based baseball simulator written in Java.  

features:
- Simulates a full baseball game between two teams
- Randomized outcomes tuned to reflect real baseball statistics
- Play-by-play commentary with configurable delay
- players read from json files
- Team stats tracked and displayed at the end of the game
- individual player stats tracked and displayed at the end of the game, and optionally saved to a csv

wishes:
- player attributes (speed, power, contact, etc) that affect outcomes
- base stealing
- simulate multiple games and track season stats
- save/load teams and players from files
- irc/discord bot integration

hopefully we'll be able to get this chugging along soon enough to be able to play eldritch abominations and add super spooky stats

Example Output:
```
Hit ball - Out!
Inning: 11 (Bottom Half)
Pitcher: Eve
at Bat: Away Team
Batter: Grace
Score: Home Team 6 : Away Team 5
Status: oo- | ---- | ---
░░□░░
░/░\░
■░■░□
░\░/░
░░■░░

Grace hit ball - Out!`

```

Example stats card:
```
### Batting Stats: 
Player            PA  AB   H  CO  1B  2B  3B  HR  BB  SO  RBI    TB    AVG    OBP    SLG
Alice #1          14  14   6   6   5   0   1   0   0   2    0     8  0.429  0.429  0.571
Bob #42           15  12   4   4   2   2   0   0   3   4    2     6  0.333  0.467  0.500
Charlie #2        15  12   2   9   1   0   1   0   3   1    2     4  0.167  0.333  0.333
Diana #3          13  11   4   5   3   0   0   1   2   2    2     7  0.364  0.462  0.636
Grace #1          14  13   4   6   2   1   1   0   1   3    2     7  0.308  0.357  0.538
Heidi #42         13  13   2   8   1   0   1   0   0   3    0     4  0.154  0.154  0.308
Ivan #2           11  10   3   6   2   1   0   0   1   1    1     4  0.300  0.364  0.400
Judy #3           12  11   5   5   3   1   1   0   1   1    1     8  0.455  0.500  0.727

### Pitching Stats: 
Pitcher           BF   IP   H   R  ER  BB  SO    HR    ERA   WHIP    K/9
Eve               50 11.0  14   5   5   3   8     0   4.09   1.55   6.55
Kate              57 11.0  16   6   6   8   9     1   4.91   2.18   7.36
```
