package edu.friday.service;

import edu.friday.entity.SysUserRole;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Collection;

/**
 * <p>
 * 用户和角色关联表 服务类
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
public interface ISysUserRoleService extends IService<SysUserRole> {

    Collection<String> selectRolePermissionByUserId(Long userId);
}
