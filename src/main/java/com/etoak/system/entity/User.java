package com.etoak.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.lang.reflect.Type;

@Data
@TableName("ai_user")
public class User {

    /**
     * Java中的数据类型
     * 2种/无数种
     * Integer，是基本数据类型int的包装类
     * Integer是引用数据类型，相较于基本数据类型int，可以接收null
     * 所以此处需要使用对应的包装类
     *
     * 基本数据类型 ：boolean   char       byte  short  int      long  float  double
     * 对应包装类：   Boolean   Character  Byte  Short  Integer  Long  Float  Double
     */
    //标识数据库中的主键，type = IdType.AUTO根据数据库的自增策略，自动生成主键
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String password;

    private String nickname;

    private String phone;

    private int role;

    //@TableField("createTime")
    private String createTime;


}
