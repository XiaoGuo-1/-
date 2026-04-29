package com.schulte.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schulte.entity.Score;
import com.schulte.entity.AccountBinding;
import com.schulte.mapper.ScoreMapper;
import com.schulte.mapper.AccountBindingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ScoreService extends ServiceImpl<ScoreMapper, Score> {

    @Autowired
    private AccountBindingMapper accountBindingMapper;

    public Score saveScore(Long userId, Integer gridSize, Long timeUsed,
                           String contentType, String orderType, Integer isCompleted) {
        Score score = new Score();
        score.setUserId(userId);
        score.setGridSize(gridSize);
        score.setContentType(contentType != null ? contentType : "number");
        score.setOrderType(orderType != null ? orderType : "asc");
        score.setTimeUsed(timeUsed);
        score.setIsCompleted(isCompleted != null ? isCompleted : 1);
        this.save(score);
        return score;
    }

    public List<Score> getScoreList(Long userId, Integer page, Integer pageSize, Integer gridSize) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getUserId, userId);
        if (gridSize != null && gridSize >= 3 && gridSize <= 8) {
            wrapper.eq(Score::getGridSize, gridSize);
        }
        wrapper.eq(Score::getIsCompleted, 1);
        wrapper.orderByDesc(Score::getCreatedAt);

        int offset = (page - 1) * pageSize;
        return this.baseMapper.selectList(wrapper);
    }

    public Map<String, Object> getStats(Long userId, Integer gridSize) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getUserId, userId);
        wrapper.eq(Score::getIsCompleted, 1);
        if (gridSize != null && gridSize >= 3 && gridSize <= 8) {
            wrapper.eq(Score::getGridSize, gridSize);
        }

        List<Score> scores = this.list(wrapper);
        Map<String, Object> stats = new HashMap<>();

        if (scores.isEmpty()) {
            stats.put("totalCount", 0L);
            stats.put("avgTime", 0L);
            stats.put("bestTime", 0L);
            stats.put("totalScores", scores);
            return stats;
        }

        long totalCount = scores.size();
        long totalTime = scores.stream().mapToLong(Score::getTimeUsed).sum();
        long avgTime = totalTime / totalCount;
        long bestTime = scores.stream().mapToLong(Score::getTimeUsed).min().orElse(0);

        stats.put("totalCount", totalCount);
        stats.put("avgTime", avgTime);
        stats.put("bestTime", bestTime);
        stats.put("totalScores", scores);
        return stats;
    }

    public Map<String, Object> getCrossPlatformStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Score::getUserId, userId);
        wrapper.eq(Score::getIsCompleted, 1);

        List<Score> allScores = this.list(wrapper);
        stats.put("totalCount", allScores.size());
        stats.put("totalScores", allScores);

        if (!allScores.isEmpty()) {
            long totalTime = allScores.stream().mapToLong(Score::getTimeUsed).sum();
            stats.put("avgTime", totalTime / allScores.size());
            stats.put("bestTime", allScores.stream().mapToLong(Score::getTimeUsed).min().orElse(0));
        } else {
            stats.put("avgTime", 0L);
            stats.put("bestTime", 0L);
        }

        return stats;
    }
}
