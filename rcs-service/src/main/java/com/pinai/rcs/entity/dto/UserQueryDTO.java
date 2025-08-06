package com.pinai.rcs.entity.dto;

import lombok.Data;

/**
 * 用户查询dto
 *
 * @author pinai
 * @date 2021/12/02
 */
@Data
public class UserQueryDTO {

    private String userName;

    private String nickName;

    private Integer pageNo;

    private Integer pageSize;
}
