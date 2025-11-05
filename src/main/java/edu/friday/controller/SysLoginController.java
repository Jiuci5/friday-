package edu.friday.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.friday.common.result.RestResult;
import edu.friday.common.security.LoginUser;
import edu.friday.common.security.service.ISysLoginService;
import edu.friday.common.security.service.SysPermissionService;
import edu.friday.common.security.service.TokenService;
import edu.friday.entity.SysMenu;
import edu.friday.entity.SysUser;
import edu.friday.model.vo.SysMenuVO;
import edu.friday.model.vo.SysUserVO;
import edu.friday.service.ISysMenuService;
import edu.friday.service.ISysUserService;
import edu.friday.utils.http.ServletUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.Servlet;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 用户信息表 前端控制器
 * </p>
 *
 * @author baomidou
 * @since 2025-03-19
 */
@RestController
public class SysLoginController {

    //1、加载业务层
    @Resource
    ISysLoginService loginService;
    @Resource
    private TokenService tokenService;
    @Resource
    private SysPermissionService sysPermissionService;
    @Resource
    ISysMenuService menuService;

    /**
     * 登录
     */
    @PostMapping("/login")
    public RestResult login(
            String username,String password, String uuid) {

        // 调用服务方法
        return RestResult.success("登录成功", loginService.login(username, password, "123",uuid));
    }


    /**
     * 登录
     */
    @GetMapping("/getInfo")
    public RestResult getInfo() {

        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        SysUserVO userVO = loginUser.getUser();
        //角色集合
        Set<String> roles = sysPermissionService.getRolePermission(userVO);
        //权限集合
        Set<String> permissions = sysPermissionService.getMenuPermission(userVO);
        RestResult restResult = RestResult.success();
        if (roles.contains("1")) {
            restResult.put("roles", "admin");
        } else {
            restResult.put("roles", "user");
        }
        //restResult.put("roles", roles);
        restResult.put("permissions", permissions);
        restResult.put("user", userVO);
        // 调用服务方法
        return restResult;
    }

    /**
     * 登录
     */
    @GetMapping("/getRouters")
    public RestResult getRouters() {
        // 调用服务方法
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        SysUserVO userVO = loginUser.getUser();
        List<SysMenuVO> menus = menuService.selectMenuTreeByRoleId(userVO.getRoleIds());
        return RestResult.success("登录成功", menuService.buildMenus(menus));
    }
}
