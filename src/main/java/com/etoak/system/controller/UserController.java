package com.etoak.system.controller;

import com.etoak.system.entity.User;
import com.etoak.system.mapper.UserMapper;
import com.etoak.system.service.UserService;
import com.etoak.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    UserService userService;

    @Autowired
    UserMapper userMapper;

    //http://localhost:9090/user/test?id=1
    @GetMapping("/test")
    public ResultVO<User> test(int id){

        User user = userMapper.selectById(id);
        user.setPassword(null);
        return ResultVO.success(user);
    }

    /**
     * 登录注册
     */
    @GetMapping("/login")
    public ResultVO<User> login(String phone,String password){

        User uu =  userService.loginOrRegister(phone,password);
        return ResultVO.success(uu);
    }

}

