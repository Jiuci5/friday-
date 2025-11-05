package edu.friday.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.friday.entity.SysMenu;
import com.baomidou.mybatisplus.extension.service.IService;
import edu.friday.model.vo.RouterVO;
import edu.friday.model.vo.SysMenuVO;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 菜单权限表 服务类
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
public interface ISysMenuService extends IService<SysMenu> {

    List<SysMenuVO> selectMenuTreeByRoleId(Set<String> roleIds);

    List<RouterVO> buildMenus(List<SysMenuVO> menus);

    Page<SysMenu> getAllMenus(Page<SysMenu> page, String menuName, String status);

    List<SysMenu> getAllMenus();

    int insert(SysMenu menu);

    int updateMenu(SysMenu menu);
}
