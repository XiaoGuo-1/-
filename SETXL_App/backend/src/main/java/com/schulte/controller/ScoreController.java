package com.schulte.controller;

import com.schulte.entity.Score;
import com.schulte.service.ScoreService;
import com.schulte.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/score")
@CrossOrigin(origins = "*")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    private Map<String, Object> success(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", message);
        return result;
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = success(message);
        result.put("data", data);
        return result;
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 400);
        result.put("message", message);
        return result;
    }

    @PostMapping("/save")
    public Map<String, Object> saveScore(
            @RequestBody Map<String, Object> params,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(token);

        if (userId == null) {
            return error("无效的Token");
        }

        Integer gridSize = params.get("gridSize") != null ? Integer.valueOf(params.get("gridSize").toString()) : null;
        Long timeUsed = params.get("timeUsed") != null ? Long.valueOf(params.get("timeUsed").toString()) : null;
        String contentType = (String) params.get("contentType");
        String orderType = (String) params.get("orderType");
        Integer isCompleted = params.get("isCompleted") != null ? (Integer) params.get("isCompleted") : 1;

        if (gridSize == null || gridSize < 3 || gridSize > 8) {
            return error("方格大小必须是3~8");
        }
        if (timeUsed == null || timeUsed <= 0) {
            return error("用时必须大于0");
        }

        Score score = scoreService.saveScore(userId, gridSize, timeUsed, contentType, orderType, isCompleted);
        return success("成绩保存成功", score);
    }

    @GetMapping("/list")
    public Map<String, Object> getScoreList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "50") Integer pageSize,
            @RequestParam(required = false) Integer gridSize,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(token);

        if (userId == null) {
            return error("无效的Token");
        }

        List<Score> scoreList = scoreService.getScoreList(userId, page, pageSize, gridSize);

        Map<String, Object> result = new HashMap<>();
        result.put("list", scoreList);
        return success("获取成功", result);
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats(
            @RequestParam(required = false) Integer gridSize,
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(token);

        if (userId == null) {
            return error("无效的Token");
        }

        Map<String, Object> stats = scoreService.getStats(userId, gridSize);
        return success("获取成功", stats);
    }

    @GetMapping("/crossPlatformStats")
    public Map<String, Object> getCrossPlatformStats(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(token);
        if (userId == null) {
            return error("无效的Token");
        }
        Map<String, Object> stats = scoreService.getCrossPlatformStats(userId);
        return success("获取成功", stats);
    }
}
