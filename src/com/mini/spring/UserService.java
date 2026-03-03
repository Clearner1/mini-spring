package com.mini.spring;

@MyComponent
public class UserService {
    @MyAutowired
    private UserDao userDao;

    public void saveUser() {
        System.out.println("UserService: Business logic starting...");
        userDao.add();
        System.out.println("UserService: User saved successfully!");
    }
}
