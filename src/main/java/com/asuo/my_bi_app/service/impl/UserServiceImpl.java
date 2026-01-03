package com.asuo.my_bi_app.service.impl;

import com.asuo.my_bi_app.common.BusinessException;
import com.asuo.my_bi_app.mapper.UserMapper;
import com.asuo.my_bi_app.model.entity.User;
import com.asuo.my_bi_app.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword) {
        // 1. 校验
        if (StringUtils.isAnyBlank(userAccount, userPassword, checkPassword)) {
            throw new BusinessException(400, "参数为空");
        }
        if (userAccount.length() < 4) {
            throw new BusinessException(400, "账号过短");
        }
        if (userPassword.length() < 6 || checkPassword.length() < 6) {
            throw new BusinessException(400, "密码过短");
        }
        if (!userPassword.equals(checkPassword)) {
            throw new BusinessException(400, "两次输入的密码不一致");
        }

        // 2. 检查账号是否重复
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_account", userAccount);
        long count = this.count(queryWrapper);
        if (count > 0) {
            throw new BusinessException(400, "账号已存在");
        }

        // 3. 插入数据
        User user = new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(userPassword); // 实际项目中这里需要加密，比如 MD5
        // user.setUsername("默认昵称"); // 可选

        boolean saveResult = this.save(user);
        if (!saveResult) {
            throw new BusinessException(500, "注册失败，数据库错误");
        }

        return user.getId();
    }
}
