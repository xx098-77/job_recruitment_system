package com.recruit.dto;

import javax.validation.constraints.NotBlank;

public class PositionDTO {

    @NotBlank(message = "岗位名称不能为空")
    private String name;

    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}