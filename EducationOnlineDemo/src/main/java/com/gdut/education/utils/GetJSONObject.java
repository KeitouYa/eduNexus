package com.gdut.education.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gdut.education.pojo.Homework;
import com.gdut.education.pojo.Material;
import com.gdut.education.pojo.SubmitHomework;
import com.gdut.education.pojo.User;
import com.gdut.education.result.Result;


/**
 * @Classname GetJSONObject
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/20 11:08
 * @Version 1.0
 */
public class GetJSONObject {
    public static Result getJsonObjectParam(JSONObject param){
        //param.type file_path file_name
        if(param !=null){
            JSONObject jsonObject= JSON.parseObject(String.valueOf(param));
            String type = jsonObject.getString("type");
            String file_path = jsonObject.getString("file_path");
            String file_name = jsonObject.getString("file_name");
            if(AboutSpringUtil.idIsSpringEquals("1",type)){
                Homework homework = new Homework();
                homework.setHomework_path(file_path);
                homework.setHomework_name(file_name);
                homework.setTitle(jsonObject.getString("title"));
                homework.setContent(jsonObject.getString("content"));
                homework.setDeadline(jsonObject.getString("deadline"));
                homework.setFk_user_id(jsonObject.getInteger("fk_user_id"));
                homework.setFk_course_id(jsonObject.getInteger("fk_course_id"));
                System.out.println(homework);
                return new Result<Homework>(0,"作业",new Homework());
            }else if(AboutSpringUtil.idIsSpringEquals("2",type)){
                SubmitHomework submitHomework = new SubmitHomework();
                submitHomework.setSubmit_path(file_path);
                submitHomework.setSubmit_name(file_name);
                return new Result<SubmitHomework>(0,"提交的作业文件",new SubmitHomework());
            }else if(AboutSpringUtil.idIsSpringEquals("3",type)){
                Material material = new Material();
                material.setMaterial_path(file_path);
                material.setMaterial_name(file_name);
                return new Result<Material>(0,"材料",new Material());
            }
        }

        return new Result(0,"作业",null);
    }

    //测试
    public static void main(String[] args) {
        System.out.println(GetJSONObject.getJsonObjectParam(null));
    }
}
