package com.pinai.rcs.service.satoken;

import cn.dev33.satoken.stp.StpInterface;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * stp接口impl
 *
 * @author pinai
 * @date 2021/12/13
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Autowired
    private AuthService authService;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        List<String> roleList = getRoleList(loginId, loginType);
        List<PermissionDO> permission = authService.getRolePermission(roleList);
        List<String> collect = permission.stream().map(PermissionDO::getPath).collect(Collectors.toList());
        return collect;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return authService.getUserRoleKeyList((String) loginId);
    }
}
