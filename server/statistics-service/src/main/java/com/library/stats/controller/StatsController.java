package com.library.stats.controller;

import com.library.common.Result;
import com.library.stats.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/rank")
    public Result<List<Map<String, Object>>> getRanking() {
        return Result.success(statsService.getRanking());
    }

    @GetMapping("/active")
    public Result<List<Map<String, Object>>> getActiveReaders() {
        return Result.success(statsService.getActiveReaders());
    }
}
