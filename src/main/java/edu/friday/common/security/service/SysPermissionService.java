package edu.friday.common.security.service;

import edu.friday.model.vo.SysUserVO;
import edu.friday.service.ISysMenuService;
import edu.friday.service.ISysRoleMenuService;
import edu.friday.service.ISysRoleService;
import edu.friday.service.ISysUserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class SysPermissionService {
    @Autowired
    private ISysUserRoleService userRoleService;

    @Autowired
    private ISysRoleMenuService roleMenuService;

    /**
     *
     * @param user
     * @return 角色ids
     */
    public Set<String> getRolePermission(SysUserVO user) {
        Set<String> roles = new HashSet<String>();
        // 管理员拥有所有权限
        if (user.isAdmin()) {
            roles.add("1");
        } else {
            roles.addAll(userRoleService.selectRolePermissionByUserId(user.getUserId()));
        }
        return roles;
    }

    /**
     * 获取菜单数据权限
     *
     * @param user 用户信息
     * @return 菜单权限信息
     */
    public Set<String> getMenuPermission(SysUserVO user) {
        Set<String> roles = new HashSet<>();
        // 管理员拥有所有权限
        if (user.isAdmin()) {
            roles.add("*:*:*");
        } else {
            Set<String> roleId = getRolePermission(user);
            roles.addAll(roleMenuService.selectMenuPermsByUserId(roleId));

        }
        return roles;
    }
}
