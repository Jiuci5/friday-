package edu.friday.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import edu.friday.entity.SysUserRole;
import edu.friday.mapper.SysUserRoleMapper;
import edu.friday.service.ISysUserRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 用户和角色关联表 服务实现类
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRole> implements ISysUserRoleService {

    @Resource
    private SysUserRoleMapper userRoleMapper;

    /**
     * 返回该用户对应的角色ID
     * @param userId
     * @return
     */
    @Override
    public Set<String> selectRolePermissionByUserId(Long userId) {

       List<SysUserRole>  userRoleList = userRoleMapper.selectList(new QueryWrapper<SysUserRole>().eq("user_id", userId));
       Set<String> permsSet = new HashSet<>();
       for (SysUserRole sysUserRole : userRoleList) {
           if (sysUserRole.getRoleId() != null) {
               permsSet.add(sysUserRole.getRoleId().toString());
           }
       }
        return permsSet;
    }
}
