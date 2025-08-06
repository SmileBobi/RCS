package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户角色
 *
 * @author pinai
 * @date 2021/11/30
 */
@Data
@TableName("t_sys_user_role")
@AllArgsConstructor
@NoArgsConstructor
public class UserRole implements Serializable {

    private String userId;

    private String roleId;
}
