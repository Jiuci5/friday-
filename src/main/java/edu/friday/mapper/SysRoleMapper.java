package edu.friday.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import edu.friday.entity.SysRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import edu.friday.entity.SysUser;

import java.util.List;

/**
 * <p>
 * 角色信息表 Mapper 接口
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
public interface SysRoleMapper extends BaseMapper<SysRole> {

    int update(SysRole role);

    Long selectCount(QueryWrapper<SysUser> roleKey);
}
