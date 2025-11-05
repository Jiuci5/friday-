package edu.friday.service;

import edu.friday.entity.SysRoleMenu;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Collection;
import java.util.Set;

/**
 * <p>
 * 角色和菜单关联表 服务类
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
public interface ISysRoleMenuService extends IService<SysRoleMenu> {

    Collection<String> selectMenuPermsByUserId(Set<String> roleIdStr);
}
