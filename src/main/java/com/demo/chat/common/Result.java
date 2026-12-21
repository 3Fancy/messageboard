package com.demo.chat.common;

import lombok.Data;

@Data
public class Result<T>{
    private int code;
    private String msg;
    private T data;
    //方法的合法重载，根据方法名以及传入的参数区分
    public static <T> Result<T> ok(T data){
        Result<T> r=new Result<>();
        r.code=200;r.msg="success";r.data=data;
        return r;
    }
    public static <T> Result<T> ok(String msg, T data) {
        Result<T> r = new Result<>();
        r.code = 200; r.msg = msg; r.data = data;
        return r;
    }
    public static <T> Result<T> fail(int code, String msg) {
        Result<T> r = new Result<>();
        r.code = code;
        r.msg = msg;
        r.data = null;
        return r;
    }
}
