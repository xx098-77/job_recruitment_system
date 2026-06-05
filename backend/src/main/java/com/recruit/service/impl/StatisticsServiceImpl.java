package com.recruit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.dto.StatisticsDTO;
import com.recruit.entity.Position;
import com.recruit.mapper.PositionMapper;
import com.recruit.service.StatisticsService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Resource
    private PositionMapper positionMapper;

    @Override
    public StatisticsDTO getDashboard() {
        StatisticsDTO dto = new StatisticsDTO();
        List<Position> all = positionMapper.selectList(null);
        dto.setTotalPositions(all.size());

        long draftCount = 0, pendingCount = 0, publishedCount = 0, closedCount = 0;
        double totalActiveDays = 0;
        int closedWithActivity = 0;

        for (Position p : all) {
            switch (p.getStatus()) {
                case "draft":     draftCount++;     break;
                case "pending":   pendingCount++;   break;
                case "published": publishedCount++; break;
                case "closed":    closedCount++;    break;
            }
            // 计算已关闭岗位的活跃天数
            if ("closed".equals(p.getStatus()) || "archived".equals(p.getStatus())) {
                if (p.getPublishTime() != null && p.getCloseTime() != null) {
                    long days = ChronoUnit.DAYS.between(p.getPublishTime(), p.getCloseTime());
                    totalActiveDays += days;
                    closedWithActivity++;
                }
            }
        }

        dto.setDraftCount(draftCount);
        dto.setPendingCount(pendingCount);
        dto.setPublishedCount(publishedCount);
        dto.setClosedCount(closedCount);
        dto.setAvgActiveDays(closedWithActivity > 0 ? totalActiveDays / closedWithActivity : 0);

        return dto;
    }
}