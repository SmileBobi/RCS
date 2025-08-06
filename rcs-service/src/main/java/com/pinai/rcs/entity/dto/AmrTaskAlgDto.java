package com.pinai.rcs.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class AmrTaskAlgDto extends BaseTaskAlgDto {

    private List<AmrSubTaskAlgDto> subTaskAlgDtoList;

}
