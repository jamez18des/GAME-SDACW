package uk.ac.mmu.game.domain;

public interface Player {

    boolean isHome();

    boolean isAtEnd();

    int getPosition();

    String getName();

    void advance(int steps);

    int peekPosition(int steps);

    void setPosition(int boardPosition);

    int getHomePosition();

    int getEndPosition();

    String getTrackDescription();
}
