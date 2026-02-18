package leaderboard.controller;

import leaderboard.model.LeaderboardEntry;
import leaderboard.service.LeaderboardService;

import java.util.List;
import java.util.Set;

public class LeaderboardController {

    private final LeaderboardService service;

    public LeaderboardController(LeaderboardService service) {
        this.service = service;
    }

    public Set<String> getSupportedGames() {
        return service.getSupportedGames();
    }

    public void createLeaderboard(
            String leaderboardId,
            String gameId,
            long startEpochSeconds,
            long endEpochSeconds) {
        service.createLeaderboard(
                leaderboardId, gameId, startEpochSeconds, endEpochSeconds);
    }

    public void submitScore(String gameId, String userId, int score) {
        service.submitScore(gameId, userId, score);
    }

    public List<LeaderboardEntry> getLeaderboard(String leaderboardId) {
        return service.getLeaderboard(leaderboardId);
    }

    public List<LeaderboardEntry> getTop(String leaderboardId, int x) {
        return service.getTop(leaderboardId, x);
    }

    public List<LeaderboardEntry> listPlayersPrev(
            String leaderboardId, String userId, int n) {
        return service.listPlayersPrev(leaderboardId, userId, n);
    }

    public List<LeaderboardEntry> listPlayersNext(
            String leaderboardId, String userId, int n) {
        return service.listPlayersNext(leaderboardId, userId, n);
    }
}
