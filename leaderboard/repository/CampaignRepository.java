package leaderboard.repository;

import leaderboard.model.LeaderboardCampaign;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CampaignRepository {
    void save(LeaderboardCampaign campaign);
    Optional<LeaderboardCampaign> findById(String leaderboardId);
    List<LeaderboardCampaign> findByGameId(String gameId);
    Set<String> getSupportedGames();
}
