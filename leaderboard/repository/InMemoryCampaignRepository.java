package leaderboard.repository;

import leaderboard.model.LeaderboardCampaign;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCampaignRepository implements CampaignRepository {

    private final Map<String, LeaderboardCampaign> byId = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> byGame = new ConcurrentHashMap<>();

    @Override
    public void save(LeaderboardCampaign campaign) {
        byId.put(campaign.getLeaderboardId(), campaign);
        byGame.computeIfAbsent(campaign.getGameId(), k -> ConcurrentHashMap.newKeySet())
              .add(campaign.getLeaderboardId());
    }

    @Override
    public Optional<LeaderboardCampaign> findById(String leaderboardId) {
        return Optional.ofNullable(byId.get(leaderboardId));
    }

    @Override
    public List<LeaderboardCampaign> findByGameId(String gameId) {
        Set<String> ids = byGame.getOrDefault(gameId, Set.of());
        List<LeaderboardCampaign> res = new ArrayList<>();
        for (String id : ids) res.add(byId.get(id));
        return res;
    }

    @Override
    public Set<String> getSupportedGames() {
        return byGame.keySet();
    }
}
