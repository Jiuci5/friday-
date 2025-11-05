package edu.friday.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.friday.entity.SysMenu;
import edu.friday.entity.SysRoleMenu;
import edu.friday.entity.SysUserRole;
import edu.friday.mapper.SysMenuMapper;
import edu.friday.mapper.SysRoleMenuMapper;
import edu.friday.mapper.SysUserMapper;
import edu.friday.mapper.SysUserRoleMapper;
import edu.friday.model.vo.MetaVO;
import edu.friday.model.vo.RouterVO;
import edu.friday.model.vo.SysMenuVO;
import edu.friday.service.ISysMenuService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import edu.friday.utils.BeanUtils;
import edu.friday.utils.RedisCache;
import edu.friday.utils.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 菜单权限表 服务实现类
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements ISysMenuService {

    @Resource
    private SysMenuMapper menuMapper;
    @Resource
    private SysRoleMenuMapper roleMenuMapper;
    @Resource
    private RedisCache redisCache;

    @Override
    public List<SysMenuVO> selectMenuTreeByRoleId(Set<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 构建 redis 缓存的 key
        String redisKey = "roleId:" + String.join(",", roleIds);

        // 先从 Redis 缓存中查询
        List<SysMenu> menus = (List<SysMenu>) redisCache.getValue(redisKey);
        if (menus == null || menus.isEmpty()) {
            // 1. 查询角色对应的菜单 ID 列表
            List<Long> menuIds = roleMenuMapper.selectList(
                    new QueryWrapper<SysRoleMenu>().in("role_id", roleIds)
            ).stream().map(SysRoleMenu::getMenuId).distinct().collect(Collectors.toList());

            if (menuIds.isEmpty()) {
                return Collections.emptyList();
            }

            // 2. 根据菜单 ID 查询菜单表，获取完整的菜单信息
            List<SysMenu> menuList = menuMapper.selectBatchIds(menuIds);
            List<SysMenuVO> menuVOList = BeanUtils.copyProperties(menuList, SysMenuVO.class);
            // 将菜单数据按 parentId 分类
            Map<Long, List<SysMenuVO>> menuMap = menuVOList.stream()
                    .collect(Collectors.groupingBy(SysMenuVO::getParentId));

            // 将菜单树构建成并缓存
            List<SysMenuVO> menuTree = buildMenuTree(menuMap, 0);
            redisCache.storeToken(redisKey, menuList, 1200, 1);  // 缓存数据
            return menuTree;
        }

        // 如果 Redis 缓存命中
        List<SysMenuVO> menuVOList = BeanUtils.copyProperties(menus, SysMenuVO.class);
        Map<Long, List<SysMenuVO>> menuMap = menuVOList.stream()
                .collect(Collectors.groupingBy(SysMenuVO::getParentId));
        return buildMenuTree(menuMap, 0);
    }

    private List<SysMenuVO> buildMenuTree(Map<Long, List<SysMenuVO>> menuMap, long parentId) {
        List<SysMenuVO> menuTree = new ArrayList<>();
        List<SysMenuVO> childMenus = menuMap.get(parentId);
        if (childMenus != null) {
            for (SysMenuVO menu : childMenus) {
                menu.setChildren(buildMenuTree(menuMap, menu.getMenuId()));
                removeNullFields(menu);  // 删除null字段
                menuTree.add(menu);
            }
        }
        return menuTree;
    }

    // 辅助方法，删除对象中的 null 字段
    private void removeNullFields(Object obj) {
        if (obj == null) return;
        try {
            // 反射获取对象的所有字段
            Field[] fields = obj.getClass().getDeclaredFields();
            for (Field field : fields) {
                field.setAccessible(true); // 设置字段可访问
                Object value = field.get(obj);
                // 如果字段值为null，则将其置为null
                if (value == null) {
                    field.set(obj, null); // 删除null字段
                }
            }
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<RouterVO> buildMenus(List<SysMenuVO> menus) {
        List<RouterVO> routers = new LinkedList<>();
        for (SysMenuVO menu : menus) {
            RouterVO router = new RouterVO();
            router.setName(StringUtils.capitalize(menu.getPath()));
            router.setPath(menu.getPath());
            router.setComponent(StringUtils.isEmpty(menu.getComponent()) ? "Layout" : menu.getComponent());
            router.setMeta(new MetaVO(menu.getMenuName(), menu.getIcon()));

            if ("M".equals(menu.getMenuType()) && menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                router.setAlwaysShow(true);
                router.setRedirect("noRedirect");
                router.setChildren(buildMenus(menu.getChildren()));
            }
            removeNullFields(router);  // 删除null字段
            routers.add(router);
        }
        return routers;
    }

    /**
     * 查询菜单列表
     * @param page
     * @param menuName
     * @param status
     * @return
     */
    @Override
    public Page<SysMenu> getAllMenus(Page<SysMenu> page, String menuName, String status) {
        //1、查询条件
        QueryWrapper<SysMenu>  queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(menuName)) {
            queryWrapper.eq("menu_name", menuName);
        }
        //查询分页
        return baseMapper.selectPage(page, queryWrapper);
    }

    @Override
    public List<SysMenu> getAllMenus() {
        QueryWrapper<SysMenu>  queryWrapper = new QueryWrapper<>();
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public int insert(SysMenu menu) {
        return baseMapper.insert(menu);
    }

    @Override
    public int updateMenu(SysMenu menu) {
        return menuMapper.updateMenu(menu);
    }
}


