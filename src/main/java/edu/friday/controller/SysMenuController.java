package edu.friday.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.friday.common.result.RestResult;
import edu.friday.entity.SysMenu;
import edu.friday.entity.SysUser;
import edu.friday.service.ISysMenuService;
import edu.friday.utils.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 菜单权限表 前端控制器
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
@RestController
@RequestMapping("/system/menu")
public class SysMenuController {

    // 1、加载业务层
    @Resource
    private ISysMenuService menuService;


    /**
     * 请求 URL:
     * http://localhost:9527/system/menu/list
     * 请求方法:
     * GET
     * @return
     */
//    @GetMapping("/list")
//    public RestResult list() {
//        // 调用服务方法
//        return RestResult.success(menuService.getAllMenus());
//    }
    @GetMapping("/list")
    public RestResult list(
            @RequestParam(required = false, value = "menuName") String menuName,
            @RequestParam(required = false, value = "visible") Integer visible) {

        try {
            // 构建查询条件 new一个查询对象
            QueryWrapper<SysMenu> queryWrapper = new QueryWrapper<>();

            // 菜单名称模糊查询
            if (StringUtils.isNotBlank(menuName)) {
                queryWrapper.like("menu_name", menuName);
            }

            // 菜单状态精确查询
            if (visible != null) {
                queryWrapper.eq("visible", visible);
            }

            // 排序条件（可根据实际需求调整）
            queryWrapper.orderByAsc("parent_id", "order_num");

            // 执行查询
            List<SysMenu> menuList = menuService.list(queryWrapper);

            return RestResult.success("查询成功", menuList);
        } catch (Exception e) {
            //log.error("查询菜单列表失败", e);
            return RestResult.error("查询菜单列表失败");
        }
    }

    /**
     *请求 URL:
     * http://localhost:9527/system/menu/add
     * 请求方法:
     * POST
     * 新增菜单
     */

//    @PostMapping("/add")
//    public RestResult add(@RequestBody SysMenu menu) {
//        // 调用服务方法
//        //新增一个判断
//       int a =  menuService.insert(menu);
//       if (a > 0) {
//           return RestResult.success("新增成功！");
//       }
//        return RestResult.error("新增失败！");
//    }
//新增、删除、修改 int   查询一条SysMenu，list<SysMenu>

    @PostMapping("/add")
    public RestResult add(@RequestBody SysMenu menu) {
        // 调用服务方法
        //新增一个判断
        boolean a =  menuService.saveOrUpdate(menu);
        if (a) {
            return RestResult.success("新增成功！");
        }
        return RestResult.error("新增失败！");
    }


    /**
     * 请求 URL:
     * /system/menu/getOne
     * 请求方法:GET
     * 参数 menuId
     * 功能：根据菜单id去查询数据库菜单表
     */
//    @GetMapping("/getOne")
//    public RestResult getOne(@RequestParam(value = "menuId") String menuId) {
//        // 调用服务方法
//        //新增一个判断
//        int a =  menuService.insert(menu);
//        if (a > 0) {
//            return RestResult.success("新增成功！");
//        }
//        return RestResult.error("新增失败！");
//    }

    @GetMapping("/getOne")
    public RestResult getOne(@RequestParam(value = "menuId") String menuId) {
        // 调用服务方法
        //menuService.getOne 这个getOne这个是框架自带方法
        QueryWrapper<SysMenu> queryWrapper = new QueryWrapper<>();
        //根据ID查询
        queryWrapper.eq("menu_id", menuId);

        SysMenu menu =  menuService.getOne(queryWrapper);
        if (menu != null) {
            return RestResult.success(menu);
        }
        return RestResult.error("查询失败！");
    }

//    @GetMapping("/getOne")
//    public RestResult getOne(@RequestParam(value = "menuId") String menuId) {
//        // 调用服务方法
//        //menuService.getById
//
//        SysMenu menu = menuService.getById(menuId);
//        if (menu != null) {
//            return RestResult.success(menu);
//        }
//        return RestResult.error("查询失败！");
//    }

//    @GetMapping("/getOne")
//    public RestResult getOne(@RequestParam(value = "menuId") String menuId) {
//        // 调用服务方法
//        //menuService.getOne 这个getOne这个是框架自带方法
//        QueryWrapper<SysMenu> queryWrapper = new QueryWrapper<>();
//        //根据ID查询
//        queryWrapper.eq("menu_id", menuId);
//        List<SysMenu> menu = menuService.list(queryWrapper);
//        if (menu != null) {
//            return RestResult.success(menu.get(0));
//        }
//        return RestResult.error("查询失败！");
//    }

    /**
     *请求 URL:
     * http://localhost:9527/system/menu/update
     * 请求方法:
     * PUT
     */
    @PutMapping("/update")
    public RestResult update(@RequestBody SysMenu menu) {
        // 调用服务方法
        //方法1 新增一个判断
       // QueryWrapper<SysMenu> queryWrapper = new QueryWrapper<>();
        //根据ID查询 可以自己设置更新条件
      //  queryWrapper.eq("menu_id", menu.getMenuId());
        //update(更新的对象, 查询条件)
       // boolean a =  menuService.update(menu, queryWrapper);
        //方法2,只能根据菜单ID去查询更新
       // boolean a =  menuService.updateById(menu);
        //方法3,如果不存在就新增，存在就更新
       // boolean a =  menuService.saveOrUpdate(menu);
        //方法4、新增成功返回1，否则返回0
        int a =   menuService.updateMenu(menu);
        if (a > 0) {
            return RestResult.success("新增成功！");
        }
        return RestResult.error("新增失败！");

    }

    /**
     * 请求 URL:
     * http://localhost:9527/system/menu/delete?menuId=1
     * 请求方法:
     * DELETE
     */
//    @DeleteMapping("/delete")
//    public RestResult delete(@RequestParam(value = "menuId") String menuId) {
//        //在删除之前增加一个判断，只能删除菜单类型为F
//        //方法1、新建一个查询条件
//        QueryWrapper<SysMenu> queryWrapper =  new QueryWrapper<>();
//        queryWrapper.eq("menu_type", "F");
//        queryWrapper.eq("menu_id", menuId);
//        //查询菜单类型为f的数据
//       boolean b =  menuService.remove(queryWrapper);
//        if (b) {
//            return RestResult.success("删除成功！！");
//        }
//        //方法2
//        //判断menuId长度,如果长度大于3
////        if (menuId.length() > 3) {
////            // 调用删除服务方法
////            boolean menu = menuService.removeById(menuId);
////            if (menu) {
////                return RestResult.success("删除成功！！");
////            }
////        }
//        return RestResult.error("这个不能删,换一个删除！！");
//    }

    @DeleteMapping("/delete")
    public RestResult deleteMenu(@RequestParam Long menuId) {
        if (menuId == null || menuId <= 0) {
            return RestResult.error("参数错误：menuId不能为空且必须大于0");
        }

        try {
            // 检查菜单是否存在
            SysMenu menu = menuService.getById(menuId);
            if (menu == null) {
                return RestResult.error("菜单不存在");
            }

            // 检查是否有子菜单
            QueryWrapper<SysMenu> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("parent_id", menuId);
            long childCount = menuService.count(queryWrapper);

            if (childCount > 0) {
                return RestResult.error("存在子菜单，请先删除子菜单");
            }

            // 执行删除操作
            boolean success = menuService.removeById(menuId);

            return success ? RestResult.success("删除成功") : RestResult.error("删除失败");
        } catch (Exception e) {
            //日志
            //log.error("删除菜单失败，menuId: {}", menuId, e);
            return RestResult.error("系统错误，删除失败");
        }
    }
}
