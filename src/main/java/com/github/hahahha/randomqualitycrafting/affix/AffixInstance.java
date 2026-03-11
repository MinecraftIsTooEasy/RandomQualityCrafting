package com.github.hahahha.randomqualitycrafting.affix;

public class AffixInstance {
    private final String affixId;
    private final int level;

    public AffixInstance(String affixId, int level) {
        this.affixId = affixId;
        this.level = level;
    }

    public String getAffixId() { return affixId; }
    public int getLevel() { return level; }

    public Affix getAffix() {
        return AffixConfig.getInstance().getAffix(affixId);
    }
}