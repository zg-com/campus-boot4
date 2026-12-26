package com.etoak.system.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.digest.MD5;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.etoak.exception.ParamException;
import com.etoak.system.entity.User;
import com.etoak.system.mapper.UserMapper;
import com.etoak.system.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
        implements UserService {

    @Override
    public User loginOrRegister(String phone, String password) {
        // 1. 根据手机号查询数据库的数据
        // select * from ai_user where phone = 133xxxxxxxx;
        QueryWrapper<User> where = new QueryWrapper<>();
        where.eq("phone", phone);
        User one = this.getOne(where);


        // 2. 判断数据是否存在
        // 2.1 如果数据不存在，注册【insert】
        if (ObjectUtil.isEmpty(one)) {
            one = new User();
            one.setPhone(phone);
            one.setPassword(MD5.create().digestHex(password));
            this.save(one);
            one.setPassword(null);
            return one;
        }
        // 2.2 如果数据存在 =》 3
        // 3. 校验密码
        // 首先做密码加密
        String pwd = MD5.create().digestHex(password);

        // 4. 判断登录成功还是失败
        if(!pwd.equals(one.getPassword())){
            throw new ParamException("密码错误，登录失败");
        }

        one.setPassword(null);

        return one;
    }
}

//http://localhost:9090/user/login?phone=13333334444&password=123123
//http://localhost:9090/user/login?phone=18354139063&password=123123
//http://localhost:9090/user/login?phone=13333334444&password=123456789




