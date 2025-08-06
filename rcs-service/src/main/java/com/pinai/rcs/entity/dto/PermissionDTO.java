package com.pinai.rcs.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * 许可dto
 *
 * @author pinai
 * @date 2021/12/06
 */
@Data
public class PermissionDTO {

    private String permissionId;

    private String parentId;

    private String title;

    private String permission;

    private String path;

    private String type;

    private String status;

    private Integer sort;

    private List<PermissionDTO> children;
}
