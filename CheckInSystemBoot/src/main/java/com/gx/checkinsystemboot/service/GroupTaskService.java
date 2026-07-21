package com.gx.checkinsystemboot.service;

import com.gx.checkinsystemboot.vo.GroupTaskUserVO;
import java.time.LocalDate;
import java.util.List;

public interface GroupTaskService {
    // 发布集体任务
    void addGroupTask(Long userId, String groupCode, String title, LocalDate startDate, LocalDate endDate);
    // 用户加入集体任务
    void joinGroupTask(Long userId, String groupCode);
    // 查询用户的集体任务列表
    List<GroupTaskUserVO> listUserTasks(Long userId);
    // 切换任务完成状态
    void toggleTask(Long taskId, Long userId);
    // 删除集体任务（新增）
    void deleteGroupTask(Long taskId, Long userId);
}