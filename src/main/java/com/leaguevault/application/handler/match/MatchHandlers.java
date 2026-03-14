package com.leaguevault.application.handler.match;

import com.leaguevault.application.query.match.*;
import com.leaguevault.domain.model.Match;

import java.util.*;
import java.util.stream.Collectors;

public class MatchHandlers {

    public static DailyRecap buildRecapStatic(String displayName,
                                  List<Match> today,
                                  List<Match> allRecent) {
        List<Match> rated = today.stream()
                .filter(m -> !m.isRemake())
                .toList();

        int wins    = (int) rated.stream().filter(Match::isWin).count();
        int losses  = rated.size() - wins;
        int remakes = (int) today.stream().filter(Match::isRemake).count();

        int lpChange = rated.stream()
                .filter(m -> m.getLpChange() != null)
                .mapToInt(Match::getLpChange)
                .sum();

        double avgKda = rated.isEmpty() ? 0 :
                rated.stream().mapToDouble(Match::getKda).average().orElse(0);

        // Meistgespielter Champion heute
        String mostPlayed = rated.stream()
                .collect(Collectors.groupingBy(Match::getChampion, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        // Bester Champion (höchstes KDA, mindestens 1 Spiel)
        String bestChamp = rated.stream()
                .collect(Collectors.groupingBy(Match::getChampion,
                        Collectors.averagingDouble(Match::getKda)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        // Bestes und schlechtestes Spiel heute
        Match bestGame  = rated.stream()
                .max(Comparator.comparingDouble(Match::getKda))
                .orElse(null);
        Match worstGame = rated.stream()
                .filter(m -> !m.isWin())
                .min(Comparator.comparingDouble(Match::getKda))
                .orElse(null);

        // Aktuelle Streaks aus allen Matches
        int[] streaks = calculateStreaks(allRecent);

        return new DailyRecap(
                displayName,
                rated.size(),
                wins, losses, remakes,
                lpChange,
                Math.round(avgKda * 100.0) / 100.0,
                mostPlayed, bestChamp,
                bestGame, worstGame,
                streaks[0], streaks[1]
        );
    }

    private static int[] calculateStreaks(List<Match> matches) {
        int winStreak = 0, lossStreak = 0;
        for (Match m : matches) {
            if (m.isRemake()) continue;
            if (m.isWin()) {
                if (lossStreak > 0) break;
                winStreak++;
            } else {
                if (winStreak > 0) break;
                lossStreak++;
            }
        }
        return new int[]{ winStreak, lossStreak };
    }

    public static MatchStats buildStatsStatic(List<Match> matches){
        List<Match> rated = matches.stream().filter(m -> !m.isRemake()).toList();
        if (rated.isEmpty()) return emptyStats();

        int wins   = (int) rated.stream().filter(Match::isWin).count();
        int losses = rated.size() - wins;

        // Champion-Statistiken
        Map<String, List<Match>> byChamp = rated.stream()
                .collect(Collectors.groupingBy(Match::getChampion));

        String mostPlayedChamp = byChamp.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue().size()))
                .map(Map.Entry::getKey).orElse("-");

        List<Match> mostPlayedMatches = byChamp.getOrDefault(mostPlayedChamp, List.of());
        int mostPlayedWins = (int) mostPlayedMatches.stream().filter(Match::isWin).count();

        // Streaks
        int[] longestStreaks = calculateLongestStreaks(rated);

        return new MatchStats(
                rated.size(), wins, losses,
                Math.round((double) wins / rated.size() * 1000.0) / 10.0,
                round2(rated.stream().mapToDouble(Match::getKda).average().orElse(0)),
                round2(rated.stream().mapToDouble(Match::getDamageDealt).average().orElse(0)),
                round2(rated.stream().mapToDouble(Match::getCsPerMinute).average().orElse(0)),
                (int) rated.stream().mapToInt(Match::getVisionScore).average().orElse(0),
                mostPlayedChamp, mostPlayedMatches.size(),
                mostPlayedMatches.isEmpty() ? 0 :
                        Math.round((double) mostPlayedWins / mostPlayedMatches.size() * 1000.0) / 10.0,
                longestStreaks[0], longestStreaks[1]
        );
    }

    public static int[] calculateLongestStreaks(List<Match> matches) {
        int maxWin = 0, maxLoss = 0, curWin = 0, curLoss = 0;
        // Älteste zuerst für korrekte Streak-Berechnung
        List<Match> byDate = matches.stream()
                .sorted(Comparator.comparing(Match::getPlayedAt))
                .toList();

        for (Match m : byDate) {
            if (m.isWin()) {
                curWin++; curLoss = 0;
                maxWin = Math.max(maxWin, curWin);
            } else {
                curLoss++; curWin = 0;
                maxLoss = Math.max(maxLoss, curLoss);
            }
        }
        return new int[]{ maxWin, maxLoss };
    }

    public static MatchStats emptyStats() {
        return new MatchStats(0,0,0,0,0,0,0,0,"-",0,0,0,0);
    }

    public static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
