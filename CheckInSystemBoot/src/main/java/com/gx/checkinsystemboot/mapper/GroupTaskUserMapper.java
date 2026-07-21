package com.gx.checkinsystemboot.mapper;

import com.gx.checkinsystemboot.entity.GroupTask;
import com.gx.checkinsystemboot.entity.GroupTaskUser;
import com.gx.checkinsystemboot.vo.GroupTaskUserVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface GroupTaskUserMapper {

    // 加入集体任务
    @Insert("INSERT INTO group_task_user(group_task_id, user_id, completed) " +
            "VALUES(#{groupTaskId}, #{userId}, #{completed})")
    int insert(GroupTaskUser record);

    // 查询用户的所有集体任务（关键：加上 creator_id）
    @Select("SELECT gtu.group_task_id, gt.title, gt.group_code, " +
            "gt.start_date, gt.end_date, gtu.completed, gt.creator_id AS creatorId " + // 👈 这里加上 creator_id
            "FROM group_task_user gtu " +
            "LEFT JOIN group_task gt ON gtu.group_task_id = gt.id " +
            "WHERE gtu.user_id = #{userId}")
    List<GroupTaskUserVO> selectUserTasks(Long userId);

    // 切换完成状态
    @Update("UPDATE group_task_user SET completed = #{completed} " +
            "WHERE group_task_id = #{groupTaskId} AND user_id = #{userId}")
    int updateCompleted(GroupTaskUser record);

    // 新增：根据ID查询任务（用于删除校验）
    @Select("SELECT * FROM group_task WHERE id = #{taskId}")
    GroupTask selectById(Long taskId);

    // 新增：删除任务
    @Delete("DELETE FROM group_task WHERE id = #{taskId}")
    int deleteById(Long taskId);

    // 新增：删除关联用户记录
    @Delete("DELETE FROM group_task_user WHERE group_task_id = #{taskId}")
    int deleteUserTasks(Long taskId);
}