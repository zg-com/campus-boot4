package com.etoak.exception;

// 是一个/是一种 extends / implements
// extends 类与类之间的关系
// implements 接口
// RuntimeException
public class ParamException extends RuntimeException {

    public ParamException(String msg){
        // msg
        // RuntimeException message
        super(msg);
    }
}
