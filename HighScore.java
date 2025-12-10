import java.io.Serializable; // For persistence
import java.util.Date;       // For timestamp

class HighScore implements Serializable, Comparable<HighScore> {
    private static final long serialVersionUID = 1L;
    private String name;
    private int score, time;
    private Date date;

    public HighScore(String name, int score, int time) {
        this.name = name;
        this.score = score;
        this.time = time;
        this.date = new Date();
    }

    public String getName() { return name; }
    public int getScore() { return score; }
    public int getTime() { return time; }
    public Date getDate() { return date; }

    @Override
    public int compareTo(HighScore other) {
        if (this.score != other.score) {
            return Integer.compare(other.score, this.score);
        }
        return Integer.compare(this.time, other.time);
    }
}
