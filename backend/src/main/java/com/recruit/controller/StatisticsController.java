package com.recruit.controller;

import com.recruit.dto.ApiResponse;
import com.recruit.dto.StatisticsDTO;
import com.recruit.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Resource
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public ApiResponse<StatisticsDTO> dashboard() {
        return ApiResponse.ok(statisticsService.getDashboard());
    }
}