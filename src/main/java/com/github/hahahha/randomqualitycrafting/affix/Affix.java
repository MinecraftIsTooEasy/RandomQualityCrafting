package com.github.hahahha.randomqualitycrafting.affix;

import moddedmite.rustedironcore.random.IntegerWeightedEntry;

public class Affix implements IntegerWeightedEntry {
    private final String id;
    private final String nameKey;
    private final String type;
    private final String effect;
    private final float base;
    private final int maxLevel;
    private final String color;
    private final int weight;

    public Affix(String id, String nameKey, String type, String effect, float base, int maxLevel, String color, int weight) {
        this.id = id;
        this.nameKey = nameKey;
        this.type = type;
        this.effect = effect;
        this.base = base;
        this.maxLevel = maxLevel;
        this.color = color;
        this.weight = weight;
    }

    public String getId() { return id; }
    public String getNameKey() { return nameKey; }
    public String getType() { return type; }
    public String getEffect() { return effect; }
    public float getBase() { return base; }
    public int getMaxLevel() { return maxLevel; }
    public String getColor() { return color; }
    public int getWeight() { return weight; }
}