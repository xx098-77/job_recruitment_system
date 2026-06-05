package com.recruit.service;

import com.recruit.dto.UploadResultDTO;
import org.springframework.web.multipart.MultipartFile;

public interface ExcelService {
    UploadResultDTO uploadPositions(MultipartFile file);
}