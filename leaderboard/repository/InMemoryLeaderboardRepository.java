package leaderboard.repository;

import leaderboard.model.LeaderboardEntry;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class InMemoryLeaderboardRepository implements LeaderboardRepository {

    private static class Board {
        TreeSet<LeaderboardEntry> ranking = new TreeSet<>();
        Map<String, LeaderboardEntry> users = new HashMap<>();
        ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    }

    private final Map<String, Board> boards = new ConcurrentHashMap<>();

    private Board board(String id) {
        return boards.computeIfAbsent(id, k -> new Board());
    }

    @Override
    public void upsertTopScore(String leaderboardId, String userId, int score) {
        Board b = board(leaderboardId);
        b.lock.writeLock().lock();
        try {
            LeaderboardEntry existing = b.users.get(userId);
            if (existing == null) {
                LeaderboardEntry entry = new LeaderboardEntry(userId, score);
                b.users.put(userId, entry);
                b.ranking.add(entry);
            } else if (score > existing.getScore()) {
                b.ranking.remove(existing);
                existing.setScore(score);
                b.ranking.add(existing);
            }
        } finally {
            b.lock.writeLock().unlock();
        }
    }

    @Override
    public List<LeaderboardEntry> getTop(String leaderboardId, int x) {
        Board b = board(leaderboardId);
        b.lock.readLock().lock();
        try {
            List<LeaderboardEntry> res = new ArrayList<>();
            Iterator<LeaderboardEntry> it = b.ranking.iterator();
            while (it.hasNext() && res.size() < x) res.add(it.next());
            return res;
        } finally {
            b.lock.readLock().unlock();
        }
    }

    @Override
    public List<LeaderboardEntry> getFull(String leaderboardId) {
        Board b = board(leaderboardId);
        b.lock.readLock().lock();
        try {
            return new ArrayList<>(b.ranking);
        } finally {
            b.lock.readLock().unlock();
        }
    }

    @Override
    public List<LeaderboardEntry> getPrev(String leaderboardId, String userId, int n) {
        Board b = board(leaderboardId);
        b.lock.readLock().lock();
        try {
            LeaderboardEntry u = b.users.get(userId);
            if (u == null) return List.of();
            Iterator<LeaderboardEntry> it = b.ranking.headSet(u, false).descendingIterator();
            List<LeaderboardEntry> res = new ArrayList<>();
            while (it.hasNext() && res.size() < n) res.add(it.next());
            return res;
        } finally {
            b.lock.readLock().unlock();
        }
    }

    @Override
    public List<LeaderboardEntry> getNext(String leaderboardId, String userId, int n) {
        Board b = board(leaderboardId);
        b.lock.readLock().lock();
        try {
            LeaderboardEntry u = b.users.get(userId);
            if (u == null) return List.of();
            Iterator<LeaderboardEntry> it = b.ranking.tailSet(u, false).iterator();
            List<LeaderboardEntry> res = new ArrayList<>();
            while (it.hasNext() && res.size() < n) res.add(it.next());
            return res;
        } finally {
            b.lock.readLock().unlock();
        }
    }
}
