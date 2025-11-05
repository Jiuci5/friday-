package edu.friday.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.friday.entity.SysUser;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 用户信息表 服务类
 * </p>
 *
 * @author baomidou
 * @since 2025-03-19
 */
public interface ISysUserService extends IService<SysUser> {

    Page<SysUser> getAllUsers(Page<SysUser> page, String num, String phoneNum,String status);

    int add(SysUser user);

    int delete(List<Long> userId);

    int update(SysUser user);

    SysUser selectUserByUserName(String username);

    Long selectUserByPhonenum(String phonenumber);

    int updateStatus(SysUser user);
}
