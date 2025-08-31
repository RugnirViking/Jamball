package game;

public class Player {
    /**
     * Represents a player in a baseball game.
     * This class holds the name of the player
     * It provides methods to update the batter's status
     */
    public String name;
    public Boolean isNativePitcher; // true if the player is a pitcher by default, false if the player is a batter by default
    public int number = 0; // the player's number on the team

    // simplified stats
    public float batting = 0; // overall batting ability
    public float pitching = 0; // overall pitching ability
    public float running  = 0; // overall running ability
    public float fielding = 0; // overall fielding ability

    // batting stats
    public float spirituality   = 0; // home runs
    public float sourness       = 0; // how likely they are to not swing at pitches outside the zone
    public float fruitiness     = 0; // doubles, also reduces foul balls
    public float thwackability  = 0; // how good they are at contact - less groundouts and flyouts, and more hits
    public float patheticism    = 0; // bad stat. higher means more likely to strike out

    // pitching stats
    public float pectincontent    = 0; // chance to be in the strike zone
    public float shakespeareanism = 0; // drama - how clutch they are
    public float iciness          = 0; // how well they pitch with runners on base
    public float fingers          = 0; // control - reduces walks and hit by pitch
    public float uselessness      = 0; // bad stat. higher means more likely to give up hits

    // running stats
    public float slipperiness   = 0; // chance to turn a single into a triple
    public float lightningicity = 0; // how fast they are; makes baserunning easier in general
    public float impatience     = 0; // how much they want to steal bases
    public float steadfastness  = 0; // runner advancement on hits
    public float guile          = 0; // advancement on outs & sac flies

    // fielding/defence stats
    public float elegance         = 0; // how good they are at catching fly balls
    public float anticapitalism   = 0; // how good they are at fielding ground balls
    public float omniscience      = 0; // how good they are at throwing out runners
    public float attentionspan    = 0; // how often they make errors

    // other stats
    public float bitterness       = 0; // something about how deep the bad vibes can go
    public float sweetness        = 0; // something about how high the good vibes can go, also helps teammates
    public float fate             = 0; // ?????


    public Player() {}

    public Player(String name) {
        this.name = name;
    }
}
