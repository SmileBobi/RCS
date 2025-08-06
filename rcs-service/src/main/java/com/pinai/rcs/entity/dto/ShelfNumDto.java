package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShelfNumDto {
    /**
     *货架总数
     */
    private Integer total;

    /**
     *任务货架数
     */
    private Integer busyShelfNum;

    /**
     *空闲货架数
     */
    private Integer freeShelfNum;
}
