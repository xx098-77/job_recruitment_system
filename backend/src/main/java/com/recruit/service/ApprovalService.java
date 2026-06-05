package com.recruit.service;

import com.recruit.entity.ApprovalRecord;
import com.recruit.entity.Position;

public interface ApprovalService {

    Position submitForApproval(Long jobId);

    Position approve(Long jobId, String comments);

    Position reject(Long jobId, String comments);

    Position closePosition(Long jobId);

    Position archivePosition(Long jobId);

    ApprovalRecord getLatestRecord(Long jobId);
}