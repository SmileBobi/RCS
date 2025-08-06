package com.pinai.rcs.entity.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 角色dto
 *
 * @author pinai
 * @date 2021/12/07
 */
@Data
public class RoleDTO implements Serializable {
    private String roleId;

    private String roleName;

    private String roleKey;
}
