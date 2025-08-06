package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户
 *
 * @author pinai
 * @date 2021/11/29
 */
@Data
@TableName("t_sys_user")
public class User implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String userId;

    private String nickName;

    private String userName;

    private String password;

    private String icon;

    private String position;

    private String mobile;

    private String email;

    private String remark;

    private String sex;

    private String createUser;

    private String updateUser;

    private String delFlag;

    /**
     * 帐号启用状态：0->启用；1->禁用
     */
    private String status;

    private Date createDate;
}