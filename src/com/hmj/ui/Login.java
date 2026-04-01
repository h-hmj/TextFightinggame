package com.hmj.ui;

import com.hmj.domain.User;
import com.hmj.util.DatabaseUtil;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * 登录注册类 - 处理用户登录和注册功能
 */
public class Login {
    
    /**
     * 启动方法 - 显示主菜单并处理用户选择
     */
    public void start() {
        while(true) {
            System.out.println("╔════════════════════════════════╗");
            System.out.println("    🎮 欢迎来到文字格斗游戏 🎮   ");
            System.out.println("╚════════════════════════════════╝");
            System.out.println("请选择操作：1登录 2注册 3忘记密码 4退出");

            Scanner sc = new Scanner(System.in);
            String choice = sc.next();

            switch (choice) {
                case "1" -> login();
                case "2" -> register();
                case "3" -> forgotPassword();
                case "4" -> {
                    System.out.println("感谢游玩，再见！");
                    DatabaseUtil.close();
                    System.exit(0);
                }
                default -> System.out.println("输入错误，请重新选择！");
            }
        }
    }

    /**
     * 登录方法
     */
    public void login(){
        Scanner sc = new Scanner(System.in);
        System.out.println("请输入用户名：");
        String username = sc.next();

        User user = DatabaseUtil.findUserByUsername(username);
        if(user == null)
        {
            System.out.println("用户名未注册，请先注册！");
            return;
        }
        
        if(!user.isStatus())
        {
            System.out.println("用户" + username + "已经锁定，请联系黑马程序员官方客服：XXX-XXXXX");
            return;
        }

        if(user.getLoginErrorCount() >= 3) {
            System.out.println("账号已锁定，无法登录！");
            return;
        }

        String code2 = getCode();
        System.out.println("验证码是：" + code2);
        
        while(true) {
            System.out.println("请输入验证码：");
            String code = sc.next();
            
            if(code.equalsIgnoreCase(code2)) {
                break;
            } else {
                System.out.println("验证码输入错误，请重新输入！");
                code2 = getCode();
                System.out.println("验证码是：" + code2);
            }
        }
        
        user = DatabaseUtil.findUserByUsername(username);
        if(user.getLoginErrorCount() >= 3) {
            System.out.println("账号已锁定，无法登录！");
            return;
        }
        
        int attemptCount = 0;
        boolean loginSuccess = false;
        
        while(attemptCount < 3) {
            System.out.println("请输入密码：");
            String password = sc.next();
            attemptCount++;
            
            String correctPassword = user.getPassword();
            if(password.equals(correctPassword)) {
                loginSuccess = true;
                user.setLoginErrorCount(0);
                DatabaseUtil.updateUser(user);
                break;
            } else {
                user.setLoginErrorCount(user.getLoginErrorCount() + 1);
                int remaining = 3 - attemptCount;
                if(remaining > 0) {
                    System.out.println("密码错误，还剩 " + remaining + " 次机会！");
                } else {
                    user.setStatus(false);
                    System.out.println("账号已锁定！");
                }
                DatabaseUtil.updateUser(user);
            }
        }
        
        if(!loginSuccess) {
            return;
        }
        
        System.out.println("登录成功！");
        
        FightingGame game = new FightingGame();
        game.gameStart(username);

    }
    
    /**
     * 注册方法 - 处理用户注册流程
     */
    public void register() {
        User user = new User();
        Scanner sc = new Scanner(System.in);
        
        while (true) {
            System.out.println("请输入用户名：");
            String username = sc.next();
            
            if (!checkLen(3, 16, username)) {
                System.out.println("用户名的长度不符合要求，必须3~16位");
                continue;
            }
            
            if (!checkUsername(username)) {
                System.out.println("用户名只能由字母、数字组成，不能是纯数字");
                continue;
            }

            if (DatabaseUtil.findUserByUsername(username) != null) {
                System.out.println("用户名已存在，请重新输入");
                continue;
            }
            
            user.setUsername(username);
            break;
        }
        
        while(true) {
            System.out.println("请输入密码：");
            String password = sc.next();
            
            if (!checkLen(3, 8, password)) {
                System.out.println("密码长度不符合要求，必须3~8位之间，请重新输入");
                continue;   
            }
            
            if(!checkPassword(password)){
                System.out.println("密码只能是字母加数字的组合，请重新输入");
                continue;   
            }
            
            System.out.println("请再次输入密码：");
            String password2 = sc.next();
            
            if (!password.equals(password2)) {
                System.out.println("两次密码不一致，请重新输入");
                continue;
            }
            
            user.setPassword(password);
            break;
        }
        
        while(true) {
            System.out.println("请输入手机号：");
            String phone = sc.next();
            
            if(checkPhone(phone)) {
                user.setPhone(phone);
                break;
            } else {
                System.out.println("手机号格式错误，必须是11位且以1开头的纯数字");
            }
        }
        
        if(DatabaseUtil.addUser(user)) {
            System.out.println("注册成功！");
        } else {
            System.out.println("注册失败，请重试！");
        }
    }

    /**
     * 忘记密码方法
     */
    public void forgotPassword() {
        Scanner sc = new Scanner(System.in);
        System.out.println("请输入用户名：");
        String username = sc.next();
        
        User user = DatabaseUtil.findUserByUsername(username);
        if(user == null) {
            System.out.println("当前用户名未注册");
            return;
        }
        
        while(true) {
            System.out.println("请输入手机号：");
            String phone = sc.next();
            
            if(phone.equals(user.getPhone())) {
                break;
            } else {
                System.out.println("手机号不正确，请重新输入！");
            }
        }
        
        while(true) {
            System.out.println("请输入新密码：");
            String newPassword = sc.next();
            
            if (!checkLen(3, 8, newPassword)) {
                System.out.println("密码长度不符合要求，必须3~8位之间，请重新输入");
                continue;   
            }
            
            if(!checkPassword(newPassword)){
                System.out.println("密码只能是字母加数字的组合，请重新输入");
                continue;   
            }
            
            System.out.println("请再次输入新密码：");
            String newPassword2 = sc.next();
            
            if (!newPassword.equals(newPassword2)) {
                System.out.println("两次密码不一致，请重新输入");
                continue;
            }
            
            user.setPassword(newPassword);
            user.setStatus(true);
            user.setLoginErrorCount(0);
            if(DatabaseUtil.updateUser(user)) {
                System.out.println("密码修改成功！");
            } else {
                System.out.println("密码修改失败，请重试！");
            }
            break;
        }
    }

    /**
     * 检查手机号格式
     * @param phone 手机号
     * @return true-格式正确，false-格式错误
     */
    public boolean checkPhone(String phone) {
        if(phone.length() != 11) {
            return false;
        }
        if(phone.charAt(0) != '1') {
            return false;
        }
        for(int i = 0; i < phone.length(); i++) {
            if(!Character.isDigit(phone.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 检查字符串长度是否在指定范围内
     * @param minLength 最小长度
     * @param maxLength 最大长度
     * @param str 待检查的字符串
     * @return true-长度符合，false-长度不符合
     */
    public boolean checkLen(int minLength, int maxLength, String str) {
        return str.length() >= minLength && str.length() <= maxLength;
    }

    /**
     * 检查用户名格式
     * 要求：至少 1 个字母，至少 1 个数字，不能有其他字符
     * @param username 用户名
     * @return true-格式正确，false-格式错误
     */
    public boolean checkUsername(String username){
        int[] arr = getCount(username);
        return arr[0] > 0 && arr[1] > 0 && arr[2] == 0;
    }

    /**
     * 统计字符串中字母、数字和其他字符的数量
     * @param userInfo 待统计的字符串
     * @return 长度为 3 的数组：[字母数，数字数，其他字符数]
     */
    public int[] getCount(String userInfo){
        int letterCount = 0;
        int numberCount = 0;
        int otherCount = 0;
        
        for (int i = 0; i < userInfo.length(); i++) {
            char c = userInfo.charAt(i);
            if (Character.isLetter(c)) {
                letterCount++;
            } else if (Character.isDigit(c)) {
                numberCount++;
            } else {
                otherCount++;
            }
        }
        
        return new int[]{letterCount, numberCount, otherCount};
    }
    
    /**
     * 检查密码格式
     * 要求：至少 1 个字母，至少 1 个数字，不能有其他字符
     * @param password 密码
     * @return true-格式正确，false-格式错误
     */
    public boolean checkPassword(String password){
        int[] arr = getCount(password);
        return arr[0] > 0 && arr[1] >= 0 && arr[2] == 0;
    }

    public static String getCode() {
        ArrayList<Character> list = new ArrayList<>();
        for(char ch = 'a'; ch <= 'z'; ch++) {
            list.add(ch);
        }
        for(char ch = 'A'; ch <= 'Z'; ch++) {
            list.add(ch);
        }

        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < 4; i++) {
            int index = (int)(Math.random() * list.size());
            char ch = list.get(index);
            sb.append(ch);
        }

        char digit = (char)('0' + (int)(Math.random() * 10));
        int digitPos = (int)(Math.random() * 5);
        sb.insert(digitPos, digit);

        return sb.toString();
    }
}
