package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.constant.CacheableKeyConstant;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.PermissionEnum;
import com.pinai.rcs.constant.PermissionResponseCode;
import com.pinai.rcs.entity.db.PermissionDO;
import com.pinai.rcs.entity.dto.PermissionNodeDTO;
import com.pinai.rcs.entity.dto.PermissionQueryDTO;
import com.pinai.rcs.helper.IdGenerator;
import com.pinai.rcs.mapper.PermissionMapper;
import com.pinai.rcs.repository.PermissionRepository;
import com.pinai.rcs.repository.RolePermissionRepository;
import com.pinai.rcs.service.PermissionService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 许可服务impl
 *
 * @author pinai
 * @date 2021/12/01
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, PermissionDO> implements PermissionService {

    @Autowired
    private IdGenerator idGenerator;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    @Override
    @CacheEvict(value = {CacheableKeyConstant.INTERCEPT_PERMISSION})
    public boolean addPermission(PermissionDO permissionDO) {
        permissionDO.setPermissionId(idGenerator.generatePermissionId());
        permissionDO.setCreateTime(DateUtil.date());
        permissionDO.setUpdateTime(DateUtil.date());
        return save(permissionDO);
    }

    @Override
    @CacheEvict(value = {CacheableKeyConstant.INTERCEPT_PERMISSION, CacheableKeyConstant.ROLE_PERMISSION})
    public boolean updatePermission(PermissionDO permissionDO) {
        PermissionDO info = permissionRepository.findPermissionInfoById(permissionDO.getPermissionId());
        if (info.getParentId().equals(PermissionEnum.PARENT_SIGN.getType()) && (!permissionDO.getParentId().equals(info.getParentId()))) {
            throw new BusinessException(PermissionResponseCode.PARENT_NODE_DIRECTORY_MODIFICATION_IS_NOT_ALLOWED, permissionDO.getPermissionId());
        }
        return permissionRepository.updatePermission(permissionDO);
    }

    @Override
    @CacheEvict(value = {CacheableKeyConstant.INTERCEPT_PERMISSION, CacheableKeyConstant.ROLE_PERMISSION})
    public boolean deletePermission(String permissionId) {
        //查询当前节点是否包含子节点、如果包含的则不允许删除、则需要删除当前节点下的所有子节点
        List<PermissionDO> childList = permissionRepository.findChildByPermissionId(permissionId);
        if (CollUtil.isNotEmpty(childList)) {
            throw new BusinessException(PermissionResponseCode.EXIST_NODE, permissionId);
        }
        //移除该资源被绑定信息
        rolePermissionRepository.delPermissionBindRole(permissionId);
        return remove(Wrappers.lambdaQuery(new PermissionDO()).eq(PermissionDO::getPermissionId, permissionId));
    }

    @Override
    public PageResult<PermissionDO> pageQuery(PermissionQueryDTO dto) {
        LambdaQueryWrapper<PermissionDO> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StrUtil.isNotBlank(dto.getPath()), PermissionDO::getPath, dto.getPath());
        wrapper.like(StrUtil.isNotBlank(dto.getName()), PermissionDO::getTitle, dto.getName());
        wrapper.orderByAsc(PermissionDO::getPermissionId);
        Page<PermissionDO> page = page(new Page<>(dto.getPageNo(), dto.getPageSize()), wrapper);
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    @Override
    public List<PermissionNodeDTO> getTree() {
        List<PermissionDO> list = list();
        return list.stream()
                .filter(menu -> menu.getParentId().equals(PermissionEnum.PARENT_SIGN.getType()))
                .map(menu -> covertTreeNode(menu, list)).collect(Collectors.toList());
    }

    private PermissionNodeDTO covertTreeNode(PermissionDO menu, List<PermissionDO> menuList) {
        PermissionNodeDTO node = new PermissionNodeDTO();
        BeanUtils.copyProperties(menu, node);
        List<PermissionNodeDTO> children = menuList.stream()
                .filter(subMenu -> subMenu.getParentId().equals(menu.getPermissionId()))
                .map(subMenu -> covertTreeNode(subMenu, menuList)).collect(Collectors.toList());
        node.setChildren(children);
        return node;
    }

    @Override
    @Cacheable(value = CacheableKeyConstant.INTERCEPT_PERMISSION)
    public List<PermissionDO> excludeDirectoryList() {
        return permissionRepository.excludeDirectoryContents();
    }
}
