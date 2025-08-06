package com.pinai.rcs.service.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.pinai.rcs.common.constant.CacheableKeyConstant;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.UserResponseCode;
import com.pinai.rcs.converter.RoleDtoConverter;
import com.pinai.rcs.converter.UserDtoConverter;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.LoginOutputDTO;
import com.pinai.rcs.entity.dto.RoleDTO;
import com.pinai.rcs.entity.dto.RolePermissionInfoDTO;
import com.pinai.rcs.entity.dto.UserAuthorizationDTO;
import com.pinai.rcs.repository.*;
import com.pinai.rcs.service.AuthService;
import com.pinai.rcs.service.RoleService;
import com.pinai.rcs.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 身份验证服务impl
 *
 * @author pinai
 * @date 2021/11/29
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    private static final String STATUS_STOP = "1";

    @Override
    public String login(User loginUser) {
        User user = userService.getUserByUserName(loginUser.getUserName());
        if (ObjectUtil.isNull(user)) {
            throw new BusinessException(UserResponseCode.USER_INFO_IS_NULL, loginUser.getUserName());
        }
        if (!PASSWORD_ENCODER.matches(loginUser.getPassword(), user.getPassword())) {
            throw new BusinessException(UserResponseCode.USER_PASSWORD_ERROR);
        }
        if (user.getStatus().equals(STATUS_STOP)) {
            throw new BusinessException(UserResponseCode.ACCOUNT_DISABLE, user.getUserName());
        }
        LoginOutputDTO outputDTO = UserDtoConverter.INSTANCE.userToLoginOutputDto(user);
        List<RoleDTO> userRole = getUserRole(outputDTO.getUserId());
        outputDTO.setRoles(userRole);
        if (CollUtil.isEmpty(userRole)) {
            throw new BusinessException(UserResponseCode.ROLE_IS_NULL, user.getUserName());
        }
        List<String> roleIds = roleToRoleIdList(userRole);
        List<PermissionDO> rolePermission = getRolePermission(roleIds);
        outputDTO.setMenu(rolePermission);
        StpUtil.login(outputDTO.getUserId());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        cacheUserSession(outputDTO);
        return tokenInfo.tokenValue;
    }

    @Override
    public boolean logout() {
        StpUtil.logout(StpUtil.getLoginId());
        return Boolean.TRUE;
    }

    @Override
    public LoginOutputDTO getUserInfo() {
        LoginOutputDTO outputDTO = StpUtil.getSession().getModel(CacheableKeyConstant.USER_INFO, LoginOutputDTO.class);
        if (ObjectUtil.isNotNull(outputDTO)) {
            List<RoleDTO> userRole = getUserRole(outputDTO.getUserId());
            outputDTO.setRoles(userRole);
            outputDTO.setMenu(getRolePermission(roleToRoleIdList(userRole)));
            return outputDTO;
        }
        return null;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = CacheableKeyConstant.USER_ROLE, key = "#userAuthorizationDTO.resourceId")
    public boolean role(UserAuthorizationDTO userAuthorizationDTO) {
        if (!userRoleRepository.delRelation(userAuthorizationDTO.getResourceId())) {
            throw new BusinessException(UserResponseCode.AUTHORIZATION_DELETE_ROLE_ERROR, userAuthorizationDTO.getResourceId());
        }
        final List<String> roles = userAuthorizationDTO.getIds();
        if (CollUtil.isNotEmpty(roles)) {
            for (String id : roles) {
                if (!userRoleRepository.addRelation(new UserRole(userAuthorizationDTO.getResourceId(), id))) {
                    throw new BusinessException(UserResponseCode.AUTHORIZATION_BIND_ROLE_ERROR, userAuthorizationDTO.getResourceId(), id);
                }
            }
        }
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = CacheableKeyConstant.ROLE_PERMISSION, key = "#userAuthorizationDTO.resourceId")
    public boolean permission(UserAuthorizationDTO userAuthorizationDTO) {
        //清除绑定关系
        rolePermissionRepository.delRelation(userAuthorizationDTO.getResourceId());
        //if (!)) {
        //    throw new BusinessException(UserResponseCode.AUTHORIZATION_DELETE_PERMISSION_ERROR, userAuthorizationDTO.getResourceId());
        //}
        final List<String> permissions = userAuthorizationDTO.getIds();
        if (CollUtil.isNotEmpty(permissions)) {
            for (String id : permissions) {
                if (!rolePermissionRepository.addRelation(new RolePermission(id, userAuthorizationDTO.getResourceId()))) {
                    throw new BusinessException(UserResponseCode.AUTHORIZATION_BIND_PERMISSION_ERROR, userAuthorizationDTO.getResourceId(), id);
                }
            }
        }
        return Boolean.TRUE;
    }

    @Override
    public List<String> getUserRoleKeyList(String userId) {
        return userService.getRoleListByUserId(userId).stream().map(Role::getRoleId).collect(Collectors.toList());
    }

    @Override
    public List<RoleDTO> getUserRole(String userId) {
        List<Role> list = userService.getRoleListByUserId(userId);
        return RoleDtoConverter.INSTANCE.roleToDto(list);
    }

    @Override
    public List<String> getRoleBindPermission(String roleId) {
        List<PermissionDO> permissionRelation = roleService.getRolePermissionRelation(roleId);
        return permissionRelation.stream().map(PermissionDO::getPermissionId).collect(Collectors.toList());
    }

    @Override
    public List<PermissionDO> getRolePermission(List<String> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return Collections.EMPTY_LIST;
        }
        List<PermissionDO> rolePermission = new ArrayList<>();
        for (String roleId : roleIds) {
            List<PermissionDO> relation = roleService.getRolePermissionRelation(roleId);
            if (CollUtil.isEmpty(relation)) {
                continue;
            }
            rolePermission.addAll(relation);
        }
        if (CollUtil.isEmpty(rolePermission)) {
            return Collections.EMPTY_LIST;
        }
        //去除角色重复的菜单
        return new ArrayList<>(new HashSet<>(rolePermission));
    }

    private void cacheUserSession(LoginOutputDTO dto) {
        SaSession session = StpUtil.getSession();
        session.set(CacheableKeyConstant.USER_INFO, dto);
    }

    private List<String> roleToRoleIdList(List<RoleDTO> roles) {
        return roles.stream().map(RoleDTO::getRoleId).collect(Collectors.toList());
    }

}
