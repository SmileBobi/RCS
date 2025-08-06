package com.pinai.rcs.service;

import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.db.User;
import com.pinai.rcs.entity.dto.LoginOutputDTO;
import com.pinai.rcs.entity.dto.RoleDTO;
import com.pinai.rcs.entity.dto.UserAuthorizationDTO;

import java.util.List;

/**
 * 身份验证服务
 *
 * @author pinai
 * @date 2021/11/29
 */
public interface AuthService {

    /**
     * 登录
     *
     * @param user 用户
     * @return {@link String}
     */
    String login(User user);

    /**
     * 注销
     *
     * @return boolean
     */
    boolean logout();


    /**
     * 获取用户信息
     *
     * @return {@link LoginOutputDTO}
     */
    LoginOutputDTO getUserInfo();


    /**
     * 授权角色
     *
     * @param userAuthorizationDTO 用户授权dto
     * @return boolean
     */
    boolean role(UserAuthorizationDTO userAuthorizationDTO);

    /**
     * 授权访问资源
     *
     * @param userAuthorizationDTO 用户授权dto
     * @return boolean
     */
    boolean permission(UserAuthorizationDTO userAuthorizationDTO);


    /**
     * 根据用户编号获取用户角色KEY集合
     *
     * @param userId 用户id
     * @return {@link List <String>}
     */
    List<String> getUserRoleKeyList(String userId);


    /**
     * 得到用户角色
     *
     * @param userId 用户id
     * @return {@link List<RoleDTO>}
     */
    List<RoleDTO> getUserRole(String userId);

    /**
     * 得到角色绑定的许可
     *
     * @param roleId 角色id
     * @return {@link List<String>}
     */
    List<String> getRoleBindPermission(String roleId);

    /**
     * 得到角色的许可
     *
     * @param roleIds 用户角色
     * @return {@link List<PermissionDO>}
     */
    List<PermissionDO> getRolePermission(List<String> roleIds);
}
