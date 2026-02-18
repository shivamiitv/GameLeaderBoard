package leaderboard.service;

import leaderboard.exception.NotFoundException;
import leaderboard.exception.ValidationException;
import leaderboard.model.LeaderboardCampaign;
import leaderboard.model.LeaderboardEntry;
import leaderboard.repository.CampaignRepository;
import leaderboard.repository.LeaderboardRepository;

import java.util.List;
import java.util.Set;

public class LeaderboardService {

    private final CampaignRepository campaignRepo;
    private final LeaderboardRepository leaderboardRepo;

    public LeaderboardService(CampaignRepository campaignRepo,
                              LeaderboardRepository leaderboardRepo) {
        this.campaignRepo = campaignRepo;
        this.leaderboardRepo = leaderboardRepo;
    }

    public Set<String> getSupportedGames() {
        return campaignRepo.getSupportedGames();
    }

    public void createLeaderboard(String leaderboardId,
                                  String gameId,
                                  long startEpochSeconds,
                                  long endEpochSeconds) {

        if (leaderboardId == null || leaderboardId.isBlank())
            throw new ValidationException("leaderboardId required");
        if (gameId == null || gameId.isBlank())
            throw new ValidationException("gameId required");
        if (startEpochSeconds >= endEpochSeconds)
            throw new ValidationException("invalid time range");

        campaignRepo.save(
                new LeaderboardCampaign(
                        leaderboardId,
                        gameId,
                        startEpochSeconds,
                        endEpochSeconds
                )
        );
    }

    public void submitScore(String gameId, String userId, int score) {
        if (score < 0 || score > 1_000_000_000)
            throw new ValidationException("invalid score");

        long now = System.currentTimeMillis() / 1000;
        List<LeaderboardCampaign> campaigns = campaignRepo.findByGameId(gameId);

        for (LeaderboardCampaign c : campaigns) {
            if (c.isActive(now)) {
                leaderboardRepo.upsertTopScore(
                        c.getLeaderboardId(),
                        userId,
                        score
                );
            }
        }
    }

    public List<LeaderboardEntry> getLeaderboard(String leaderboardId) {
        campaignRepo.findById(leaderboardId)
                .orElseThrow(() ->
                        new NotFoundException("leaderboard not found"));
        return leaderboardRepo.getFull(leaderboardId);
    }

    public List<LeaderboardEntry> getTop(String leaderboardId, int x) {
        if (x <= 0) throw new ValidationException("x must be > 0");
        return leaderboardRepo.getTop(leaderboardId, x);
    }

    public List<LeaderboardEntry> listPlayersPrev(
            String leaderboardId, String userId, int n) {
        return leaderboardRepo.getPrev(leaderboardId, userId, n);
    }

    public List<LeaderboardEntry> listPlayersNext(
            String leaderboardId, String userId, int n) {
        return leaderboardRepo.getNext(leaderboardId, userId, n);
    }
}
