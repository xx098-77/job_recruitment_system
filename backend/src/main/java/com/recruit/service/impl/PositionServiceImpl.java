package com.recruit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.recruit.dto.PositionDTO;
import com.recruit.entity.Position;
import com.recruit.mapper.PositionMapper;
import com.recruit.service.PositionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class PositionServiceImpl extends ServiceImpl<PositionMapper, Position> implements PositionService {

    @Override
    public Position createPosition(PositionDTO dto) {
        Position position = new Position();
        position.setName(dto.getName());
        position.setDescription(dto.getDescription());
        position.setStatus("draft");
        position.setCreateTime(LocalDateTime.now());
        position.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(position);
        return position;
    }

    @Override
    public Position updatePosition(Long id, PositionDTO dto) {
        Position position = baseMapper.selectById(id);
        if (position == null) {
            throw new RuntimeException("岗位不存在");
        }
        String status = position.getStatus();
        if (!"draft".equals(status) && !"pending".equals(status)) {
            throw new RuntimeException("仅草稿和待审批状态的岗位可修改");
        }
        if (StringUtils.hasText(dto.getName())) {
            position.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            position.setDescription(dto.getDescription());
        }
        position.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(position);
        return position;
    }

    @Override
    public void archivePosition(Long id) {
        Position position = baseMapper.selectById(id);
        if (position == null) {
            throw new RuntimeException("岗位不存在");
        }
        position.setStatus("archived");
        position.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(position);
    }

    @Override
    public Page<Position> pageQuery(int page, int size, String status, String name) {
        LambdaQueryWrapper<Position> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(Position::getStatus, status);
        }
        if (StringUtils.hasText(name)) {
            wrapper.like(Position::getName, name);
        }
        wrapper.orderByDesc(Position::getCreateTime);
        return baseMapper.selectPage(new Page<>(page, size), wrapper);
    }
}