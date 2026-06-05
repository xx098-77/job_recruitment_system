package com.recruit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recruit.dto.ApiResponse;
import com.recruit.dto.PositionDTO;
import com.recruit.dto.UploadResultDTO;
import com.recruit.entity.Position;
import com.recruit.service.ExcelService;
import com.recruit.service.PositionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/positions")
public class PositionController {

    @Resource
    private PositionService positionService;

    @Resource
    private ExcelService excelService;

    // 1. 新增岗位
    @PostMapping
    public ApiResponse<Position> create(@Valid @RequestBody PositionDTO dto) {
        return ApiResponse.ok(positionService.createPosition(dto));
    }

    // 2. 删除岗位（归档）
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        positionService.archivePosition(id);
        return ApiResponse.ok(null);
    }

    // 3. 修改岗位
    @PutMapping("/{id}")
    public ApiResponse<Position> update(@PathVariable Long id, @Valid @RequestBody PositionDTO dto) {
        return ApiResponse.ok(positionService.updatePosition(id, dto));
    }

    // 4. 查询单个岗位
    @GetMapping("/{id}")
    public ApiResponse<Position> getById(@PathVariable Long id) {
        Position pos = positionService.getById(id);
        if (pos == null) {
            return ApiResponse.fail(404, "岗位不存在");
        }
        return ApiResponse.ok(pos);
    }

    // 5. 分页查询
    @GetMapping
    public ApiResponse<Page<Position>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String name) {
        return ApiResponse.ok(positionService.pageQuery(page, size, status, name));
    }

    // 6. Excel批量上传
    @PostMapping("/upload")
    public ApiResponse<UploadResultDTO> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ApiResponse.fail("上传文件为空");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            return ApiResponse.fail("仅支持 .xlsx 或 .xls 格式");
        }
        return ApiResponse.ok(excelService.uploadPositions(file));
    }
}