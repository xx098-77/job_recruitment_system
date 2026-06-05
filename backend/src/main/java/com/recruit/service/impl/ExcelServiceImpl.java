package com.recruit.service.impl;

import com.recruit.dto.UploadResultDTO;
import com.recruit.entity.Position;
import com.recruit.mapper.PositionMapper;
import com.recruit.service.ExcelService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.InputStream;
import java.time.LocalDateTime;

@Service
public class ExcelServiceImpl implements ExcelService {

    @Resource
    private PositionMapper positionMapper;

    @Override
    public UploadResultDTO uploadPositions(MultipartFile file) {
        UploadResultDTO result = new UploadResultDTO();
        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int rowIdx = 1; rowIdx <= sheet.getLastRowNum(); rowIdx++) {
                Row row = sheet.getRow(rowIdx);
                if (row == null) continue;
                try {
                    String name = getCellString(row.getCell(0));
                    String description = getCellString(row.getCell(1));
                    if (name == null || name.trim().isEmpty()) {
                        result.addError("第" + (rowIdx + 1) + "行：岗位名称不能为空");
                        continue;
                    }
                    Position pos = new Position();
                    pos.setName(name.trim());
                    pos.setDescription(description != null ? description.trim() : "");
                    pos.setStatus("draft");
                    pos.setCreateTime(LocalDateTime.now());
                    pos.setUpdateTime(LocalDateTime.now());
                    positionMapper.insert(pos);
                    result.setSuccessCount(result.getSuccessCount() + 1);
                } catch (Exception e) {
                    result.addError("第" + (rowIdx + 1) + "行解析失败：" + e.getMessage());
                }
            }
        } catch (Exception e) {
            result.addError("文件解析失败：" + e.getMessage());
        }
        return result;
    }

    private String getCellString(Cell cell) {
        if (cell == null) return null;
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell);
    }
}