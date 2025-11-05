package edu.friday.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.friday.common.result.RestResult;
import edu.friday.entity.SysUser;
import edu.friday.service.ISysUserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.net.Inet4Address;
import java.net.UnknownHostException;
import java.util.List;

/**
 * <p>
 * 用户信息表 前端控制器
 * </p>
 *
 * @author baomidou
 * @since 2025-03-19
 */
@RestController
@RequestMapping("/system/user")
public class SysUserController {

    //1、加载业务层
    @Resource
    ISysUserService userService;

    /**
     * 查询所有用户
     */
    @GetMapping("/list")
    public RestResult list(
            @RequestParam(value = "pageNum", defaultValue = "1") String pageNum, // 默认第1页
            @RequestParam(value = "size", defaultValue = "10") String size, // 默认每页10条
            @RequestParam(value = "phoneNum", required = false) String phoneNum, // 可选参数
            @RequestParam(value = "userName", required = false) String userName, // 可选参数
            @RequestParam(value = "status", required = false) String status // 可选参数
    ) {
        // 进行分页
        Page<SysUser> page = new Page<>();
        page.setCurrent(Long.parseLong(pageNum)); // 设置页码
        page.setSize(Long.parseLong(size)); // 设置每页条数

        // 调用服务方法
        return RestResult.success(userService.getAllUsers(page, phoneNum, userName, status));
    }


    /**
     * 新增用户
     */
    @PostMapping("/add")
    public RestResult add(@RequestBody SysUser user) {
        //1、更改id重复报错提示
        //2、将密码加密，使用算法是BCrypt
        //3 用户名重复校验
        if (userService.selectUserByUserName(user.getUserName()) != null) {
            return RestResult.error("新增用户失败,"+user.getUserName()+"该用户名重复！！");
        }
        //4 手机号重复校验
        if (userService.selectUserByPhonenum(user.getPhonenumber()) > 0) {
            return RestResult.error("新增用户失败,"+user.getPhonenumber()+"该手机号重复！！");
        }
        //5 邮箱重复校验
        try {
            //先把未加密密码取出来
            String password = user.getPassword();
            System.out.println("加密前的密码"+password);
            //创建一个加密对象
            BCryptPasswordEncoder encoder =  new BCryptPasswordEncoder();
            //加密后替换原来密码
            password = encoder.encode(password);
            System.out.println("加密后的密码"+password);
            //更新user对象中的密码值
            user.setPassword(password);
            userService.add(user);
        } catch (Exception e) {
            if (e.getMessage().contains("Duplicate")) {
                return RestResult.error("userId"+user.getUserId() +"重复，请更改");
            }
            return RestResult.error("新增用户失败！！");
        }

        // 调用服务方法
        return RestResult.success("新增用户成功！！");
    }

    /**
     * 通过用户ID修改用户
     */
    @PostMapping("/update")
    public RestResult update(@RequestBody SysUser user) throws UnknownHostException, UnknownHostException {
        try {
            int res = userService.update(user);
            if (res < 1) {
                return RestResult.error(Inet4Address.getLocalHost().toString(), "修改失败！！！");
            }
        } catch (Exception e) {
            return RestResult.error(Inet4Address.getLocalHost().toString()+"：学号", "修改用户失败！！");
        }
        // 调用服务方法
        return RestResult.success(Inet4Address.getLocalHost().toString()+"：学号","修改用户成功！！");
    }

    /**
     * 通过用户ID修改用户状态
     */
    @PutMapping("/status")
    public RestResult status(@RequestBody SysUser user) throws UnknownHostException, UnknownHostException {
        try {
            int res = userService.updateStatus(user);
            if (res < 1) {
                return RestResult.error(Inet4Address.getLocalHost().toString(), "修改失败！！！");
            }
        } catch (Exception e) {
            return RestResult.error(Inet4Address.getLocalHost().toString()+"：学号", "修改用户失败！！");
        }
        // 调用服务方法
        return RestResult.success(Inet4Address.getLocalHost().toString()+"：学号","修改用户成功！！");
    }

    /**
     * 删除用户
     */
    @PostMapping("/delete")
    public RestResult delete(@RequestParam(value = "userIds")List<Long> userIds) throws UnknownHostException {
        // 调用服务方法
        //判断删除是否成功
        int del = userService.delete(userIds);
        if (del > 0) {
            return RestResult.success(Inet4Address.getLocalHost().toString(), "删除成功！！！");
        }
        return RestResult.error(Inet4Address.getLocalHost().toString(),"对不起，删除失败，请检查用户ID是否正确！！！");
    }
}
