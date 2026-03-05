package com.lisi.fitness.fitness_platform2.util;

import lombok.Data;

/**
 * 通用 HTTP 响应结果封装类
 * 用于统一后端 API 接口的返回格式，包含状态码、消息和数据三部分
 * 使用泛型 T 支持不同类型的数据返回
 *
 * @param <T> 响应数据的类型，可以是任意对象类型
 */
@Data
public class Result<T> {

    /**
     * HTTP 状态码
     * 用于标识请求的处理结果：
     * - 200：请求成功
     * - 500：服务器内部错误/操作失败
     * - 其他：可根据业务需要扩展（如 401-未授权，403-禁止访问等）
     */
    private Integer code;

    /**
     * 响应消息
     * 用于描述请求处理的结果信息，通常是对状态码的文字说明
     * 例如："操作成功"、"动作不存在"、"参数验证失败"等
     */
    private String message;

    /**
     * 响应数据
     * 承载实际的返回值，类型由泛型 T 决定
     * 可以是单个对象、列表、布尔值等任意类型
     */
    private T data;

    /**
     * 成功响应静态工厂方法
     * 快速创建一个成功的响应对象，默认状态码为 200
     * @param data 要返回的实际数据
     * @param <T> 数据类型泛型
     * @return 返回一个包含成功状态和数据的 Result 对象
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);           // 设置成功状态码
        result.setMessage("操作成功");  // 设置成功消息
        result.setData(data);          // 设置返回数据
        return result;
    }

    /**
     * 失败响应静态工厂方法
     * 快速创建一个失败的响应对象，默认状态码为 500
     * @param message 失败原因的描述信息
     * @param <T> 数据类型泛型（失败时通常为 null）
     * @return 返回一个包含失败状态和错误消息的 Result 对象
     */
    public static <T> Result<T> fail(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);            // 设置错误状态码
        result.setMessage(message);     // 设置错误消息
        return result;                  // 失败时 data 为 null
    }
}
