package com.recruit.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.recruit.dto.PositionDTO;
import com.recruit.entity.Position;

public interface PositionService extends IService<Position> {

    Position createPosition(PositionDTO dto);

    Position updatePosition(Long id, PositionDTO dto);

    void archivePosition(Long id);

    Page<Position> pageQuery(int page, int size, String status, String name);
}