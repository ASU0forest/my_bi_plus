package com.asuo.my_bi_app.controller;

import cn.hutool.core.bean.BeanUtil;
import com.asuo.my_bi_app.common.BaseResponse;
import com.asuo.my_bi_app.common.BusinessException;
import com.asuo.my_bi_app.common.ResultUtils;
import com.asuo.my_bi_app.common.UserConstant;
import com.asuo.my_bi_app.model.dto.UserLoginRequest;
import com.asuo.my_bi_app.model.dto.UserRegisterRequest;
import com.asuo.my_bi_app.model.dto.UserUpdateMyRequest;
import com.asuo.my_bi_app.model.entity.User;
import com.asuo.my_bi_app.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/user")
@RestController
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/login")
    public BaseResponse<User> userLogin(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request){
        String userAccount = userLoginRequest.getUserAccount();
        String userPassword = userLoginRequest.getUserPassword();

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_account", userAccount);
        queryWrapper.eq("user_password", userPassword);

        User user = userService.getOne(queryWrapper);

        if (user == null) {
            return ResultUtils.error(400, "账号或密码错误");
        }
        User safetyUser = new User();
        BeanUtil.copyProperties(user, safetyUser);
        safetyUser.setUserPassword(null);
        request.getSession().setAttribute(UserConstant.USER_LOGIN_STATE, safetyUser);

        return ResultUtils.success(safetyUser);


    }

    @GetMapping("/get/login")
    public BaseResponse<User> getLoginUser(HttpServletRequest request){
        User user = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if (user == null) {
            return ResultUtils.error(401, "未登录");
        }
        return ResultUtils.success(user);
    }

    @PostMapping("/register")
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest) {
        if (userRegisterRequest == null) {
            throw new BusinessException(400, "参数为空");
        }

        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();

        long result = userService.userRegister(userAccount, userPassword, checkPassword);

        return ResultUtils.success(result);
    }

    /**
     * 更新个人信息
     */
    @PostMapping("/update/my")
    public BaseResponse<Boolean> updateMyUser(@RequestBody UserUpdateMyRequest userUpdateMyRequest,
                                              HttpServletRequest request) {
        if (userUpdateMyRequest == null) {
            throw new BusinessException(400, "参数为空");
        }

        // 1. 获取当前登录用户
        User loginUser = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if (loginUser == null) {
            throw new BusinessException(401, "未登录");
        }

        // 2. 创建更新对象
        User user = new User();
        user.setId(loginUser.getId()); // 关键：只更新当前用户的 ID
        user.setUsername(userUpdateMyRequest.getUserName());
        user.setUserAvatar(userUpdateMyRequest.getUserAvatar());

        // 3. 更新数据库
        boolean result = userService.updateById(user);
        if (!result) {
            throw new BusinessException(500, "更新失败");
        }

        // 4. 【关键步骤】更新 Session 中的登录态
        // 必须查一遍数据库最新的数据（因为 updateById 只有修改的字段，不全）
        User currentUser = userService.getById(loginUser.getId());
        // 脱敏
        currentUser.setUserPassword(null);
        request.getSession().setAttribute(UserConstant.USER_LOGIN_STATE, currentUser);

        return ResultUtils.success(true);
    }



}
