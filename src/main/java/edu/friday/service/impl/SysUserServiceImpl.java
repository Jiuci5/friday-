package edu.friday.service.impl;



import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.friday.entity.SysUser;
import edu.friday.mapper.SysUserMapper;
import edu.friday.service.ISysUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import edu.friday.utils.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 用户信息表 服务实现类
 * </p>
 *
 * @author baomidou
 * @since 2025-03-19
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {


    /**
     * 添加数据层
     * @return
     */
    @Resource
    SysUserMapper userMapper;

    @Override
    public Page<SysUser> getAllUsers(Page<SysUser> page, String phoneNum, String userName, String status) {

        //手机号和用户名都必须输入，并且查询的结果，手机号和用户名都要符合要求
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        // 检查参数是否为空
        if (StringUtils.isNotBlank(phoneNum)) {
            queryWrapper.eq("phonenumber", phoneNum);
        }
        if (StringUtils.isNotBlank(userName)) {
            queryWrapper.eq("user_name", userName);
        }
        if (StringUtils.isNotBlank(status)) {
            queryWrapper.eq("status", status);
        }

        return userMapper.selectPage(page, queryWrapper);
    }

    @Override
    public int add(SysUser user) {
        return userMapper.insert(user);
    }

    @Override
    public SysUser selectUserByUserName(String username) {
        return userMapper.selectOne(new QueryWrapper<SysUser>().eq("user_name", username));
    }

    @Override
    public Long selectUserByPhonenum(String phonenumber) {
        return userMapper.selectCount(new QueryWrapper<SysUser>().eq("phonenumber", phonenumber));
    }

    @Override
    public int updateStatus(SysUser user) {
        // 参数校验
        if (user == null || user.getUserId() == null || user.getStatus() == null) {
            throw new IllegalArgumentException("用户ID和状态不能为空");
        }

        // 创建只更新status字段的更新操作
        return baseMapper.update(null,
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getUserId, user.getUserId())
                        .set(SysUser::getStatus, user.getStatus())
        );
    }


    @Override
    public int delete(List<Long> userId) {
        if (userId == null || userId.isEmpty()) {
            // Handle the empty list case, for example, return 0 to indicate no deletion was performed
            return 0;
        }
        return userMapper.deleteBatchIds(userId);
    }


    @Override
    public int update(SysUser user) {
        return userMapper.updateById(user);
    }

}
