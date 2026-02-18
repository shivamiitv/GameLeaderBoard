package leaderboard.model;

import java.util.Objects;

public class LeaderboardCampaign {
    private final String leaderboardId;
    private final String gameId;
    private final long startEpochSeconds;
    private final long endEpochSeconds;

    public LeaderboardCampaign(String leaderboardId, String gameId,
                               long startEpochSeconds, long endEpochSeconds) {
        this.leaderboardId = Objects.requireNonNull(leaderboardId);
        this.gameId = Objects.requireNonNull(gameId);
        this.startEpochSeconds = startEpochSeconds;
        this.endEpochSeconds = endEpochSeconds;
    }

    public String getLeaderboardId() { return leaderboardId; }
    public String getGameId() { return gameId; }

    public boolean isActive(long nowEpochSeconds) {
        return nowEpochSeconds >= startEpochSeconds &&
               nowEpochSeconds <= endEpochSeconds;
    }
}
