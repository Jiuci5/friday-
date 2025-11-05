package edu.friday.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.friday.entity.SysRole;
import edu.friday.entity.SysUser;
import edu.friday.mapper.SysRoleMapper;
import edu.friday.service.ISysRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import edu.friday.utils.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 角色信息表 服务实现类
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {

    @Resource
    SysRoleMapper roleMapper;

    @Override
    public List<SysRole> list(QueryWrapper<SysRole> queryWrapper) {
        return null;
    }

    @Override
    public Page<SysRole> getAllRole(Page<SysRole> page, String roleKey, String roleName, String status) {
        QueryWrapper<SysRole> queryWrapper = new QueryWrapper<>();
        // 检查参数是否为空
        if (StringUtils.isNotBlank(roleKey)) {
            queryWrapper.eq("role_Key", roleKey);
        }
        if (StringUtils.isNotBlank(roleName)) {
            queryWrapper.eq("role_name", roleName);
        }
        if (StringUtils.isNotBlank(status)) {
            queryWrapper.eq("status", status);
        }


        return roleMapper.selectPage(page, queryWrapper);
    }

    @Override
    public int update(SysRole role) {
        if (role == null || role.getRoleId() == null || role.getStatus() == null) {
            throw new IllegalArgumentException("用户ID和状态不能为空");
        }
        return baseMapper.update(null,
                new LambdaUpdateWrapper<SysRole>()
                        .eq(SysRole::getRoleId, role.getRoleId())
                        .set(SysRole::getStatus, role.getStatus())
        );
    }

    @Override
    public int delete(List<Long> roleId) {
        if (roleId == null || roleId.isEmpty()) {
            // Handle the empty list case, for example, return 0 to indicate no deletion was performed
            return 0;
        }
        return roleMapper.deleteBatchIds(roleId);
    }

    @Override
    public void add(SysUser user) {

    }

    @Override
    public SysRole selectRoleByUserName(String rolename) {
        return roleMapper.selectOne(new QueryWrapper<SysRole>().eq("role_name", rolename));
    }

    @Override
    public Long selectRserByRoleKey(String roleKey) {
        return roleMapper.selectCount(new QueryWrapper<SysUser>().eq("roleKey", roleKey));
    }


//    编辑


}
