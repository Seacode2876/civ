package com.civcraft.model;

import java.util.HashMap;
import java.util.Map;

public class War {
    private final String id;
    private final String attackerCiv;
    private final String defenderCiv;
    private final long startTime;
    private boolean active;
    private int attackerScore;
    private int defenderScore;
    private final Map<String, Boolean> capturedTowns; // town name -> capturedByAttacker

    public War(String attackerCiv, String defenderCiv) {
        this.id = attackerCiv.toLowerCase() + "_vs_" + defenderCiv.toLowerCase() + "_" + System.currentTimeMillis();
        this.attackerCiv = attackerCiv;
        this.defenderCiv = defenderCiv;
        this.startTime = System.currentTimeMillis();
        this.active = true;
        this.attackerScore = 0;
        this.defenderScore = 0;
        this.capturedTowns = new HashMap<>();
    }

    public String getId() { return id; }
    public String getAttackerCiv() { return attackerCiv; }
    public String getDefenderCiv() { return defenderCiv; }
    public long getStartTime() { return startTime; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getAttackerScore() { return attackerScore; }
    public void addAttackerScore(int score) { attackerScore += score; }
    public int getDefenderScore() { return defenderScore; }
    public void addDefenderScore(int score) { defenderScore += score; }
    public Map<String, Boolean> getCapturedTowns() { return capturedTowns; }

    public boolean involves(String civName) {
        return attackerCiv.equalsIgnoreCase(civName) || defenderCiv.equalsIgnoreCase(civName);
    }

    public String getOpponent(String civName) {
        return attackerCiv.equalsIgnoreCase(civName) ? defenderCiv : attackerCiv;
    }
}
