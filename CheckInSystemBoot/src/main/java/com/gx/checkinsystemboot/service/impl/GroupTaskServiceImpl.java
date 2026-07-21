package com.gx.checkinsystemboot.service.impl;

import com.gx.checkinsystemboot.entity.GroupTask;
import com.gx.checkinsystemboot.entity.GroupTaskUser;
import com.gx.checkinsystemboot.mapper.GroupTaskMapper;
import com.gx.checkinsystemboot.mapper.GroupTaskUserMapper;
import com.gx.checkinsystemboot.service.GroupTaskService;
import com.gx.checkinsystemboot.vo.GroupTaskUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class GroupTaskServiceImpl implements GroupTaskService {

    @Autowired
    private GroupTaskMapper groupTaskMapper;

    @Autowired
    private GroupTaskUserMapper groupTaskUserMapper;

    @Override
    public void addGroupTask(Long userId, String groupCode, String title, LocalDate startDate, LocalDate endDate) {
        // 1. 检查小组号是否存在
        GroupTask exist = groupTaskMapper.selectByGroupCode(groupCode);
        if (exist != null) {
            throw new RuntimeException("小组号已存在");
        }

        // 2. 插入集体任务
        GroupTask task = new GroupTask();
        task.setGroupCode(groupCode);
        task.setTitle(title);
        task.setStartDate(startDate);
        task.setEndDate(endDate);
        task.setCreatorId(userId);
        groupTaskMapper.insert(task);

        // 3. 插入用户关联
        GroupTaskUser userTask = new GroupTaskUser();
        userTask.setGroupTaskId(task.getId());
        userTask.setUserId(userId);
        userTask.setCompleted(0);
        groupTaskUserMapper.insert(userTask);
    }

    @Override
    public void joinGroupTask(Long userId, String groupCode) {
        GroupTask task = groupTaskMapper.selectByGroupCode(groupCode);
        if (task == null) {
            throw new RuntimeException("集体任务不存在");
        }

        GroupTaskUser userTask = new GroupTaskUser();
        userTask.setGroupTaskId(task.getId());
        userTask.setUserId(userId);
        userTask.setCompleted(0);
        groupTaskUserMapper.insert(userTask);
    }

    @Override
    public List<GroupTaskUserVO> listUserTasks(Long userId) {
        return groupTaskUserMapper.selectUserTasks(userId);
    }

    @Override
    public void toggleTask(Long taskId, Long userId) {
        List<GroupTaskUserVO> list = listUserTasks(userId);
        GroupTaskUserVO vo = list.stream()
                .filter(item -> item.getGroupTaskId().equals(taskId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未加入该任务"));

        GroupTaskUser userTask = new GroupTaskUser();
        userTask.setGroupTaskId(taskId);
        userTask.setUserId(userId);
        userTask.setCompleted(vo.getCompleted() == 0 ? 1 : 0);
        groupTaskUserMapper.updateCompleted(userTask);
    }

    // 新增：删除集体任务（包含权限校验）
    @Override
    public void deleteGroupTask(Long taskId, Long userId) {
        // 1. 查询任务
        GroupTask task = groupTaskUserMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }

        // 2. 校验创建者
        if (!userId.equals(task.getCreatorId())) {
            throw new RuntimeException("仅创建者可删除任务");
        }

        // 3. 删除任务和关联记录
        groupTaskUserMapper.deleteById(taskId);
        groupTaskUserMapper.deleteUserTasks(taskId);
    }
}