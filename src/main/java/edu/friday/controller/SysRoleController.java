package edu.friday.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.friday.common.result.RestResult;
import edu.friday.entity.SysMenu;
import edu.friday.entity.SysRole;
import edu.friday.entity.SysUser;
import edu.friday.service.ISysMenuService;
import edu.friday.service.ISysRoleService;
import edu.friday.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

import javax.annotation.Resource;
import java.net.Inet4Address;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 角色信息表 前端控制器
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
@Slf4j
@RestController
@RequestMapping("/system/role")
public class SysRoleController {
    @Resource
    private ISysRoleService roleService;

    @GetMapping("/list")
    public RestResult list(
            @RequestParam(value = "pageNum", defaultValue = "1") String pageNum, // 默认第1页
            @RequestParam(value = "pageSize", defaultValue = "10") String pageSize, // 默认每页10条
            @RequestParam(value = "roleKey", required = false) String roleKey, // 可选参数
            @RequestParam(value = "roleName", required = false) String roleName, // 可选参数
            @RequestParam(value = "status", required = false) String status // 可选参数
    ) {
        // 进行分页
        Page<SysRole> page = new Page<>();
        page.setCurrent(Long.parseLong(pageNum)); // 设置页码
        page.setSize(Long.parseLong(pageSize)); // 设置每页条数

        // 调用服务方法
        return RestResult.success(roleService.getAllRole(page, roleKey, roleName, status));
    }

    @PutMapping("/update")
    public RestResult update(@RequestBody SysRole role) {
        try {
            // 参数校验（可选）
            if (role == null || role.getRoleId() == null || role.getStatus() == null) {
                return RestResult.error("参数错误：角色ID和状态不能为空");
            }

            int res = roleService.update(role);
            if (res > 0) {
                return RestResult.success("角色状态更新成功");
            } else {
                return RestResult.error("未找到对应角色或更新失败");
            }
        } catch (IllegalArgumentException e) {
            return RestResult.error(e.getMessage());
        } catch (Exception e) {

            log.error("角色状态更新异常", e);  // 添加日志记录
            return RestResult.error("系统内部错误");
        }
    }

    @DeleteMapping("/delete/{roleId}")  // 使用路径变量
    public RestResult deleteRole(
            @PathVariable Long roleId  // 单个ID删除
    ) {
        int del = roleService.delete(Collections.singletonList(roleId));
        return del > 0 ?
                RestResult.success("删除成功") :
                RestResult.error("删除失败，请检查ID");
    }

    @PostMapping("/add")
    public RestResult add(@RequestBody SysRole role) {
        // 调用服务方法
        //新增一个判断
        boolean a = roleService.saveOrUpdate(role);
        if (a) {
            return RestResult.success("新增成功！");
        }
        return RestResult.error("新增失败！");
    }
}

