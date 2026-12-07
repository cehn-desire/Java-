package com.oa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.common.Result;
import com.oa.entity.User;
import com.oa.mapper.UserMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户接口：通讯录/负责人选择等场景的用户列表
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserMapper userMapper;

    /** 用户简略信息（不含敏感字段） */
    @Data
    public static class UserBrief {
        private Long id;
        private String username;
        private String realName;
        private Long deptId;
        private Long roleId;
    }

    /**
     * 用户列表（仅正常状态用户，用于任务指派、通讯录等）
     */
    @GetMapping("/list")
    public Result<List<UserBrief>> list() {
        List<User> users = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getStatus, 1)
                        .orderByAsc(User::getDeptId)
                        .orderByAsc(User::getId));
        List<UserBrief> briefs = users.stream().map(u -> {
            UserBrief b = new UserBrief();
            b.setId(u.getId());
            b.setUsername(u.getUsername());
            b.setRealName(u.getRealName());
            b.setDeptId(u.getDeptId());
            b.setRoleId(u.getRoleId());
            return b;
        }).toList();
        return Result.success(briefs);
    }
}
