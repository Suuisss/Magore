package com.example.magoze_app.data.model;

import java.util.ArrayList;
import java.util.List;

public class ListAccountUser{
    private static List<AccountUser> userList = new ArrayList<>();

    static {
        // Dữ liệu mẫu
        userList.add(new AccountUser("admin@gmail.com", "123456", "admin"));
        userList.add(new AccountUser("user@gmail.com", "123456", "user"));
    }
    //Hàm lấy danh sách tài khoản
    public static List<AccountUser> getUserList() {
        return userList;
    }
    //Hàm kiểm tra đăng nhập
    public static AccountUser login(String email, String password) {
        for (AccountUser user : userList) {
            if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }
    //Hàm thêm tài khoản mới đăng kí
    public static void register(AccountUser user) {
        userList.add(user);
    }
}
