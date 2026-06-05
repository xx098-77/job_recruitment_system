package com.recruit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recruit.entity.ApprovalRecord;
import com.recruit.entity.Position;
import com.recruit.mapper.ApprovalRecordMapper;
import com.recruit.mapper.PositionMapper;
import com.recruit.service.ApprovalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;

@Service
public class ApprovalServiceImpl implements ApprovalService {

    @Resource
    private PositionMapper positionMapper;

    @Resource
    private ApprovalRecordMapper approvalRecordMapper;

    @Override
    @Transactional
    public Position submitForApproval(Long jobId) {
        Position pos = positionMapper.selectById(jobId);
        if (pos == null) throw new RuntimeException("岗位不存在");
        if (!"draft".equals(pos.getStatus())) throw new RuntimeException("仅草稿状态可提交审批");
        pos.setStatus("pending");
        pos.setUpdateTime(LocalDateTime.now());
        positionMapper.updateById(pos);
        return pos;
    }

    @Override
    @Transactional
    public Position approve(Long jobId, String comments) {
        Position pos = positionMapper.selectById(jobId);
        if (pos == null) throw new RuntimeException("岗位不存在");
        if (!"pending".equals(pos.getStatus())) throw new RuntimeException("仅待审批状态可执行此操作");
        pos.setStatus("published");
        pos.setPublishTime(LocalDateTime.now());
        pos.setUpdateTime(LocalDateTime.now());
        positionMapper.updateById(pos);

        ApprovalRecord record = new ApprovalRecord();
        record.setJobId(jobId);
        record.setApprover("HR主管");
        record.setApprovalStatus("approved");
        record.setComments(comments);
        record.setApprovalTime(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        approvalRecordMapper.insert(record);

        return pos;
    }

    @Override
    @Transactional
    public Position reject(Long jobId, String comments) {
        Position pos = positionMapper.selectById(jobId);
        if (pos == null) throw new RuntimeException("岗位不存在");
        if (!"pending".equals(pos.getStatus())) throw new RuntimeException("仅待审批状态可执行此操作");
        pos.setStatus("draft");
        pos.setUpdateTime(LocalDateTime.now());
        positionMapper.updateById(pos);

        ApprovalRecord record = new ApprovalRecord();
        record.setJobId(jobId);
        record.setApprover("HR主管");
        record.setApprovalStatus("rejected");
        record.setComments(comments);
        record.setApprovalTime(LocalDateTime.now());
        record.setCreateTime(LocalDateTime.now());
        approvalRecordMapper.insert(record);

        return pos;
    }

    @Override
    @Transactional
    public Position closePosition(Long jobId) {
        Position pos = positionMapper.selectById(jobId);
        if (pos == null) throw new RuntimeException("岗位不存在");
        if (!"published".equals(pos.getStatus())) throw new RuntimeException("仅已发布状态可关闭");
        pos.setStatus("closed");
        pos.setCloseTime(LocalDateTime.now());
        pos.setUpdateTime(LocalDateTime.now());
        positionMapper.updateById(pos);
        return pos;
    }

    @Override
    @Transactional
    public Position archivePosition(Long jobId) {
        Position pos = positionMapper.selectById(jobId);
        if (pos == null) throw new RuntimeException("岗位不存在");
        if (!"closed".equals(pos.getStatus())) throw new RuntimeException("仅已关闭状态可归档");
        pos.setStatus("archived");
        pos.setUpdateTime(LocalDateTime.now());
        positionMapper.updateById(pos);
        return pos;
    }

    @Override
    public ApprovalRecord getLatestRecord(Long jobId) {
        LambdaQueryWrapper<ApprovalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalRecord::getJobId, jobId)
               .orderByDesc(ApprovalRecord::getCreateTime)
               .last("LIMIT 1");
        return approvalRecordMapper.selectOne(wrapper);
    }
}