package leaderboard.repository;

import leaderboard.model.LeaderboardEntry;
import java.util.List;

public interface LeaderboardRepository {
    void upsertTopScore(String leaderboardId, String userId, int score);
    List<LeaderboardEntry> getTop(String leaderboardId, int x);
    List<LeaderboardEntry> getFull(String leaderboardId);
    List<LeaderboardEntry> getPrev(String leaderboardId, String userId, int n);
    List<LeaderboardEntry> getNext(String leaderboardId, String userId, int n);
}
