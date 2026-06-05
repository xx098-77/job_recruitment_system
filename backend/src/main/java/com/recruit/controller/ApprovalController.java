package com.recruit.controller;

import com.recruit.dto.ApiResponse;
import com.recruit.entity.Position;
import com.recruit.service.ApprovalService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/positions")
public class ApprovalController {

    @Resource
    private ApprovalService approvalService;

    // 7a. 提交审批
    @PostMapping("/{id}/submit")
    public ApiResponse<Position> submit(@PathVariable Long id) {
        return ApiResponse.ok(approvalService.submitForApproval(id));
    }

    // 7b. 审批通过
    @PostMapping("/{id}/approve")
    public ApiResponse<Position> approve(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String comments = body != null ? body.getOrDefault("comments", "") : "";
        return ApiResponse.ok(approvalService.approve(id, comments));
    }

    // 7c. 审批驳回
    @PostMapping("/{id}/reject")
    public ApiResponse<Position> reject(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String comments = body != null ? body.getOrDefault("comments", "") : "";
        return ApiResponse.ok(approvalService.reject(id, comments));
    }

    // 8a. 关闭岗位
    @PostMapping("/{id}/close")
    public ApiResponse<Position> close(@PathVariable Long id) {
        return ApiResponse.ok(approvalService.closePosition(id));
    }

    // 8b. 归档
    @PostMapping("/{id}/archive")
    public ApiResponse<Position> archive(@PathVariable Long id) {
        return ApiResponse.ok(approvalService.archivePosition(id));
    }
}