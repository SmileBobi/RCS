package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 充电器地图dto
 *
 * @author pinai
 * @date 2021/11/05
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChargerMapInfoDto {
    /**
     * 编号
     */
    private Long id;

    /**
     * 显示名称
     */
    private String name;
    /**
     * 点的信息
     */
    private List<ChargerPointInfoDto> children;
}
