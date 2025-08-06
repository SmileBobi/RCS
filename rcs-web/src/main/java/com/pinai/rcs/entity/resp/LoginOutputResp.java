package com.pinai.rcs.entity.resp;

import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.dto.PermissionNodeDTO;
import com.pinai.rcs.entity.dto.RoleDTO;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 登录输出分别地
 *
 * @author pinai
 * @date 2021/12/07
 */
@Data
public class LoginOutputResp implements Serializable {

    private String userId;

    private String nickName;

    private String userName;

    private String icon;

    private String position;

    private String mobile;

    private String email;

    private String remark;

    private String sex;

    private String status;

    private Date createDate;

    private List<RoleDTO> roles;

    private List<PermissionDO> menu;
}
