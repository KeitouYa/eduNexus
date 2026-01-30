package com.gdut.education.result;

import lombok.Data;

/**
 * @Classname ResultOnlyData
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/25 11:39
 * @Version 1.0
 */
@Data
public class ResultOnlyData<T> {
    private T datas;
    public ResultOnlyData(T datas){
        this.datas = datas;
    }
}
