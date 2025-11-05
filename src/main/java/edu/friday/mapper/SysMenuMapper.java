package edu.friday.mapper;

import edu.friday.entity.SysMenu;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Update;

/**
 * <p>
 * 菜单权限表 Mapper 接口
 * </p>
 *
 * @author Baomidou
 * @since 2025-03-23
 */
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    @Update("UPDATE sys_menu SET " +
            "menu_name = #{menuName}, " +
            "parent_id = #{parentId}, " +
            "order_num = #{orderNum}, " +
            "path = #{path}, " +
            "component = #{component}, " +
            "is_frame = #{isFrame}, " +
            "menu_type = #{menuType}, " +
            "visible = #{visible}, " +
            "perms = #{perms}, " +
            "icon = #{icon}, " +
            "update_by = #{updateBy}, " +
            "update_time = #{updateTime}, " +
            "remark = #{remark} " +
            "WHERE menu_id = #{menuId}")
    int updateMenu(SysMenu menu);
}
