package edu.friday.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.friday.entity.SysRole;
import com.baomidou.mybatisplus.extension.service.IService;
import edu.friday.entity.SysUser;

import java.util.List;

/**
 * <p>
 * 角色信息表 服务类
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
public interface ISysRoleService extends IService<SysRole> {

    List<SysRole> list(QueryWrapper<SysRole> queryWrapper);

    Page<SysRole> getAllRole(Page<SysRole> page, String roleKey, String roleName, String status);

    int update(SysRole role);

    int delete(List<Long> roleIds);

    void add(SysUser user);
    SysRole selectRoleByUserName(String username);

    Long selectRserByRoleKey(String roleKey);
}
