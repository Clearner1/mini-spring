package com.mini.spring;

public class Test {
    public static void main(String[] args) {
        // 1. Launch our mini Spring container and register classes
        MyApplicationContext context = new MyApplicationContext(UserDao.class, UserService.class);

        // 2. Retrieve the bean 'userService' from the container
        UserService userService = (UserService) context.getBean("userService");

        // 3. Test if the dependency injection worked
        userService.saveUser();
    }
}
