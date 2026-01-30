package com.gdut.education.result;

/**
 * @Classname Result
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/25 11:36
 * @Version 1.0
 */

import lombok.Data;

/**
 *  处理结果: 0 : 成功  1 : 失败
 *  例子：
 *  {status=0, msg='查询成功', data=数据}
 *  {status=1, msg='查询失败', data=数据}
 */
@Data
public class Result<T> {
    /**
     * 处理结果: 0 : 成功  1 : 失败
     */
    private Integer status;
    /**
     * 服务器返回的提示信息（包括成功提示消息和错误消息）
     */
    private String msg;
    /**
     * 服务器的返回数据（即使出错，也要返回空对象，不能直接返回null）
     */
    private T data;
    /**
     * 返回数据的记录条数
     */
    private Long size;

    /**
     * 构造器
     */

    public Result(Integer status, String msg) {
        this.status = status;
        this.msg = msg;
    }

    public Result(Integer status, String msg, T data){
        this.status = status;
        this.msg = msg;
        this.data = data;
    }

    public Result(Integer status, String msg, T data, Long size) {
        this.status = status;
        this.msg = msg;
        this.data = data;
        this.size = size;
    }


}
