package edu.friday.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import edu.friday.entity.SysMenu;
import edu.friday.entity.SysRoleMenu;
import edu.friday.mapper.SysMenuMapper;
import edu.friday.mapper.SysRoleMenuMapper;
import edu.friday.service.ISysRoleMenuService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import edu.friday.utils.RedisCache;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * <p>
 * 角色和菜单关联表 服务实现类
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
@Service
public class SysRoleMenuServiceImpl extends ServiceImpl<SysRoleMenuMapper, SysRoleMenu> implements ISysRoleMenuService {

    @Resource
    private SysRoleMenuMapper roleMenuMapper;

    @Resource
    private SysMenuMapper menuMapper;

    @Resource
    private RedisCache redisCache;

    @Override
    public Collection<String> selectMenuPermsByUserId(Set<String> roleIdStr) {
        Set<String> permsSet = new HashSet<>();

        // 使用 QueryWrapper 对 roleIdStr 进行查询
        QueryWrapper<SysRoleMenu> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("role_id", roleIdStr);  // 使用 in 查询，避免单条查询多次执行

        // 批量查询所有角色菜单
        List<SysRoleMenu> roleMenus = roleMenuMapper.selectList(queryWrapper);

        // 获取所有唯一的菜单ID
        Set<Long> menuIds = new HashSet<>();
        for (SysRoleMenu roleMenu : roleMenus) {
            if (roleMenu.getMenuId() != null) {
                menuIds.add(roleMenu.getMenuId());
            }
        }

        // 如果 menuIds 不为空，批量查询菜单数据
        if (!menuIds.isEmpty()) {
            List<SysMenu> menus = menuMapper.selectBatchIds(new ArrayList<>(menuIds)); // 批量查询
            for (SysMenu menu : menus) {
                if (menu != null && menu.getPerms() != null) {
                    permsSet.add("/" + menu.getPerms().replaceAll(":", "/"));
                }
            }
            // 缓存角色菜单权限
            redisCache.storeToken("roleId" + roleIdStr, menus,1200, 1);
        }

        return permsSet;
    }

}
