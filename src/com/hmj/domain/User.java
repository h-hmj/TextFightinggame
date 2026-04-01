package com.hmj.domain;

import java.util.Random;

public class User {
    //属性：id、用户名、密码、状态、登录失败次数、手机号
    private String id;
    private String username;
    private String password;
    private boolean status;
    private int loginErrorCount;
    private String phone;

    //空参构造
    public User() {
        id = creatId();
        status = true;
        loginErrorCount = 0;
    }

    //带参构造
    public User(String id, String username, String password) {
        id = creatId();
        this.username = username;
        this.password = password;
        status =true;
        loginErrorCount = 0;
    }

    //用户无法设置，是自动生成的，格式为：heima+5位数字的随机数
    public String creatId() {
        StringBuilder sb = new StringBuilder("heima");
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            int num = random.nextInt(10);
            sb.append(num);
        }
        return sb.toString();
    }
    //getter和setter方法

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public int getLoginErrorCount() {
        return loginErrorCount;
    }

    public void setLoginErrorCount(int loginErrorCount) {
        this.loginErrorCount = loginErrorCount;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
