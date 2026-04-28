package uk.ac.mmu.game.domain.rules;

public interface EndRuleStrategy {

    int applyRule(int currentIndex, int steps, int endIndex);
}
