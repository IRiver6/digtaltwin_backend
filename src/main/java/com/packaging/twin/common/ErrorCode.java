package com.packaging.twin.common;

/**
 * 自定义错误码枚举类
 * 用于定义系统中使用的各种错误码及其对应描述信息
 */
public enum ErrorCode {



    // 成功状态码
    SUCCESS(0, "ok"),                    // 操作成功


    // 客户端错误码 (4xx)
    PARAMS_ERROR(40000, "请求参数错误"),   // 请求参数错误
    NOT_LOGIN_ERROR(40100, "未登录"),     // 用户未登录
    NO_AUTH_ERROR(40101, "无权限"),       // 用户无权限访问
    NOT_FOUND_ERROR(40400, "请求数据不存在"), // 请求的资源不存在
    FORBIDDEN_ERROR(40300, "禁止访问"),    // 禁止访问


    // 服务器错误码 (5xx)
    SYSTEM_ERROR(50000, "系统内部异常"),   // 系统内部发生异常
    OPERATION_ERROR(50001, "操作失败");


    /**
     * 状态码
     */
    private final int code;

    /**
     * 信息
     */
    private final String message;

/**
 * 构造函数：用于创建ErrorCode对象
 * @param code 错误代码，用于标识具体的错误类型
 * @param message 错误信息，用于描述错误的具体内容
 */
    ErrorCode(int code, String message) {  // 构造函数，初始化错误代码和错误信息
        this.code = code;        // 将传入的code参数赋值给对象的code属性
        this.message = message;  // 将传入的message参数赋值给对象的message属性
    }

/**
 * 获取代码值的方法
 * @return 返回当前代码值
 */
    public int getCode() {
        return code; // 返回code变量的值
    }

/**
 * 获取消息的方法
 * @return 返回消息内容
 */
    public String getMessage() {
        return message;    // 返回message变量的值
    }

}
