package com.etoak.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.etoak.system.entity.User;

public interface UserService extends IService<User> {

    User loginOrRegister(String phone, String password);

}
