package Player;

public interface Player {

    boolean isHome();
    boolean isAtEnd();
    int getPostions();
    String getName();
    void advance(int steps);
    int peekPosition(int steps);
    void setPosition(int boardPosition);
    int getHomePosition();
    int getEndPosition();
}
