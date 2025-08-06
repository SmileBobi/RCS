package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 充电器点dto
 *
 * @author pinai
 * @date 2021/11/05
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChargerPointInfoDto {
    /**
     * id
     */
    private Long id;
    /**
     * 名字
     */
    private String name;
}
