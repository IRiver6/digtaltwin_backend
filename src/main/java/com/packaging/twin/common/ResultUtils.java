package com.packaging.twin.common;

/**
 * 返回工具类
 * 提供统一的成功和失败响应方法
 */
public class ResultUtils {

    /**
     * 成功响应方法
     * 用于返回操作成功的响应，包含数据和默认的成功消息"ok"

     *
     * @param data 要返回的数据
     * @param <T> 数据类型
     * @return 返回一个包含成功状态码、数据和消息的BaseResponse对象
     */
    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(200, data, "success");
    }

    /**
     * 失败响应方法
     * 使用预设的错误代码创建失败响应

     *
     * @param errorCode 预设的错误代码对象
     * @return 返回一个包含错误状态码、null数据和错误消息的BaseResponse对象
     */
    public static BaseResponse error(ErrorCode errorCode) {
        return new BaseResponse<>(errorCode);
    }

    /**
     * 失败响应方法
     * 使用自定义的错误代码和消息创建失败响应

     *
     * @param code 自定义的错误代码
     * @param message 自定义的错误消息
     * @return
     */
    public static BaseResponse error(int code, String message) {
        return new BaseResponse(code, null, message);
    }

    /**
     * 失败
     *
     * @param errorCode
     * @return
     */
    public static BaseResponse error(ErrorCode errorCode, String message) {
        return new BaseResponse(errorCode.getCode(), null, message);
    }
}
