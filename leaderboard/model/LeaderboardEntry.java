package leaderboard.model;

import java.util.Objects;

public class LeaderboardEntry implements Comparable<LeaderboardEntry> {
    private final String userId;
    private int score;

    public LeaderboardEntry(String userId, int score) {
        this.userId = Objects.requireNonNull(userId);
        this.score = score;
    }

    public String getUserId() { return userId; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    @Override
    public int compareTo(LeaderboardEntry other) {
        if (this.score != other.score) {
            return Integer.compare(other.score, this.score);
        }
        return this.userId.compareTo(other.userId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LeaderboardEntry)) return false;
        return userId.equals(((LeaderboardEntry) o).userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }
}
