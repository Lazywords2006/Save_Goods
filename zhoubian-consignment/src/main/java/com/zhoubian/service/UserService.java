package com.zhoubian.service;

import com.zhoubian.dao.UserDao;
import com.zhoubian.entity.User;
import com.zhoubian.util.PasswordUtil;

import java.math.BigDecimal;
import java.sql.SQLException;

public class UserService {
    private final UserDao userDao = new UserDao();

    public User login(String username, String password) throws SQLException {
        if (isBlank(username) || isBlank(password)) {
            return null;
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null || !PasswordUtil.matches(password.trim(), user.getPassword())) {
            return null;
        }
        return user;
    }

    public void register(User user) throws SQLException {
        validateRegisterUser(user);
        if (userDao.findByUsername(user.getUsername().trim()) != null) {
            throw new IllegalArgumentException("用户名已存在，请更换后再注册。");
        }
        user.setUsername(user.getUsername().trim());
        user.setPassword(PasswordUtil.hash(user.getPassword().trim()));
        user.setRealName(trimToEmpty(user.getRealName()));
        user.setPhone(trimToEmpty(user.getPhone()));
        int id = userDao.addMember(user);
        user.setId(id);
        user.setRole("member");
        user.setBalance(BigDecimal.ZERO);
    }

    private void validateRegisterUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("注册信息不能为空。");
        }
        if (isBlank(user.getUsername())) {
            throw new IllegalArgumentException("用户名不能为空。");
        }
        if (isBlank(user.getPassword())) {
            throw new IllegalArgumentException("密码不能为空。");
        }
        if (user.getUsername().trim().length() < 3) {
            throw new IllegalArgumentException("用户名至少需要 3 个字符。");
        }
        if (user.getPassword().trim().length() < 6) {
            throw new IllegalArgumentException("密码至少需要 6 个字符。");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
