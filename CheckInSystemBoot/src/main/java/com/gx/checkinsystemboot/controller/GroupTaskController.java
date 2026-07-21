package com.gx.checkinsystemboot.controller;

import com.gx.checkinsystemboot.common.Result;
import com.gx.checkinsystemboot.service.GroupTaskService;
import com.gx.checkinsystemboot.vo.GroupTaskUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/task/group")
public class GroupTaskController {

    @Autowired
    private GroupTaskService groupTaskService;

    // 1. 发布集体任务
    @PostMapping("/add")
    public Result<Void> add(@RequestBody Map<String, Object> params) {
        if (params.get("userId") == null || params.get("groupCode") == null ||
                params.get("title") == null || params.get("startDate") == null || params.get("endDate") == null) {
            return Result.fail("参数不能为空");
        }

        Long userId = Long.valueOf(params.get("userId").toString());
        String groupCode = params.get("groupCode").toString();
        String title = params.get("title").toString();
        LocalDate startDate = LocalDate.parse(params.get("startDate").toString());
        LocalDate endDate = LocalDate.parse(params.get("endDate").toString());

        groupTaskService.addGroupTask(userId, groupCode, title, startDate, endDate);
        return Result.success();
    }

    // 2. 加入集体任务
    @PostMapping("/join")
    public Result<Void> join(@RequestBody Map<String, Object> params) {
        if (params.get("userId") == null || params.get("groupCode") == null) {
            return Result.fail("参数不能为空");
        }

        Long userId = Long.valueOf(params.get("userId").toString());
        String groupCode = params.get("groupCode").toString();

        groupTaskService.joinGroupTask(userId, groupCode);
        return Result.success();
    }

    // 3. 列表
    @GetMapping("/list")
    public Result<List<GroupTaskUserVO>> list(@RequestParam Long userId) {
        List<GroupTaskUserVO> list = groupTaskService.listUserTasks(userId);
        return Result.success(list);
    }

    // 4. 切换完成状态
    @PostMapping("/toggle")
    public Result<Void> toggle(@RequestBody Map<String, Object> params) {
        if (params.get("taskId") == null || params.get("userId") == null) {
            return Result.fail("参数不能为空");
        }

        Long taskId = Long.valueOf(params.get("taskId").toString());
        Long userId = Long.valueOf(params.get("userId").toString());

        groupTaskService.toggleTask(taskId, userId);
        return Result.success();
    }

    // 5. 首页待办
    @GetMapping("/todo")
    public Result<List<GroupTaskUserVO>> todo(@RequestParam Long userId) {
        List<GroupTaskUserVO> list = groupTaskService.listUserTasks(userId).stream()
                .filter(t -> t.getCompleted() == 0)
                .collect(Collectors.toList());
        return Result.success(list);
    }

    // 6. 新增：删除集体任务（仅创建者可删）
    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Object> params) {
        if (params.get("taskId") == null || params.get("userId") == null) {
            return Result.fail("参数不能为空");
        }

        Long taskId = Long.valueOf(params.get("taskId").toString());
        Long userId = Long.valueOf(params.get("userId").toString());

        groupTaskService.deleteGroupTask(taskId, userId);
        return Result.success();
    }
}