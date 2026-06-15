package com.ttms.util;

import lombok.Data;
import java.io.Serializable;

@Data
public class Result<T> implements Serializable {
    private Integer resCode;
    private String resMsg;
    private T data;
    
    public static final Integer SUCCESS_CODE = 10000;
    public static final Integer ERROR_CODE = 10001;
    
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setResCode(SUCCESS_CODE);
        result.setResMsg("操作成功");
        return result;
    }
    
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setResCode(SUCCESS_CODE);
        result.setResMsg("操作成功");
        result.setData(data);
        return result;
    }
    
    public static <T> Result<T> success(String msg, T data) {
        Result<T> result = new Result<>();
        result.setResCode(SUCCESS_CODE);
        result.setResMsg(msg);
        result.setData(data);
        return result;
    }
    
    public static <T> Result<T> error() {
        Result<T> result = new Result<>();
        result.setResCode(ERROR_CODE);
        result.setResMsg("操作失败");
        return result;
    }
    
    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.setResCode(ERROR_CODE);
        result.setResMsg(msg);
        return result;
    }
    
    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setResCode(code);
        result.setResMsg(msg);
        return result;
    }
}
