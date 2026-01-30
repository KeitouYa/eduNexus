package com.gdut.education.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.common.utils.BinaryUtil;
import com.aliyun.oss.model.*;
import com.gdut.education.constant.OssConstant;

import com.gdut.education.pojo.Homework;
import com.gdut.education.pojo.Material;
import com.gdut.education.pojo.SubmitHomework;
import com.gdut.education.result.Result;
import com.gdut.education.service.HomeworkService;
import com.gdut.education.service.MaterialService;
import com.gdut.education.service.SubmitHomeworkService;
import com.gdut.education.utils.AboutSpringUtil;

import com.gdut.education.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @Classname OssController
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/15 9:45
 * @Version 1.0
 */
@RestController
public class OssController {
    //发布作业
    @Autowired
    private HomeworkService homeworkService;
    //提交作业
    @Autowired
    private SubmitHomeworkService submitHomeworkService;
    //上传资料
    @Autowired
    private MaterialService materialService;


    /**
     * 上传文件
     * @return
     */
    @CrossOrigin //跨域
    @RequestMapping("oss/policy")
    public Map<String,String>  policy(){

        // 填写Host地址，格式为https://bucketname.endpoint。
        String host = "https://"+ OssConstant.bucket+"."+OssConstant.endpoint;
        //设置上传回调URL，即回调服务器地址，用于处理应用服务器与OSS之间的通信。OSS会在文件上传完成后，把文件上传信息通过此回调URL发送给应用服务器。
        String callbackUrl = "https://192.168.0.0:8888";
        // 设置上传到OSS文件的前缀，可置空此项。置空后，文件将上传至Bucket的根目录下。
        //文件夹2022-10-15_dir
        //比如以日期为文件夹
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String data = simpleDateFormat.format(new Date());
        String time = String.valueOf(System.currentTimeMillis())+"_";
//        System.out.println("文件前缀："+time);
        String dir = "edu-online/"+time; //用户上传文件指定路径-使用时间戳的方法，永远不会重复
        //文件路径

        // 创建ossClient实例。
        OSS ossClient = new OSSClientBuilder().build(OssConstant.endpoint, OssConstant.accessId,OssConstant.accessKey); //上传回调

        try {
            long expireTime = 30;
            long expireEndTime = System.currentTimeMillis() + expireTime * 1000;
            Date expiration = new Date(expireEndTime);
            // PostObject 请求最大可支持的文件大小为5GB
            PolicyConditions policyConds = new PolicyConditions();
            policyConds.addConditionItem(PolicyConditions.COND_CONTENT_LENGTH_RANGE, 0, 1048576000);
            policyConds.addConditionItem(MatchMode.StartWith, PolicyConditions.COND_KEY, dir);

            //生成一个postPolicy
            String postPolicy = ossClient.generatePostPolicy(expiration, policyConds);
            byte[] binaryData = postPolicy.getBytes("utf-8");
            String encodedPolicy = BinaryUtil.toBase64String(binaryData);
            //得到一个签名
            String postSignature = ossClient.calculatePostSignature(postPolicy);

            Map<String, String> respMap = new LinkedHashMap<String, String>();
            respMap.put("accessId", OssConstant.accessId);
            respMap.put("policy", encodedPolicy);
            respMap.put("signature", postSignature);
            respMap.put("dir", dir);
            respMap.put("host", host);
            respMap.put("expire", String.valueOf(expireEndTime / 1000));
            // respMap.put("expire", formatISO8601Date(expiration));
            return respMap; //返回给前端上传文件所需要的信息

        }catch (OSSException oe) {
            System.out.println("Caught an OSSException, which means your request made it to OSS, "
                    + "but was rejected with an error response for some reason.");
            System.out.println("Error Message:" + oe.getErrorMessage());
            System.out.println("Error Code:" + oe.getErrorCode());
            System.out.println("Request ID:" + oe.getRequestId());
            System.out.println("Host ID:" + oe.getHostId());
        } catch (Throwable ce) {
            System.out.println("Caught an ClientException, which means the client encountered "
                    + "a serious internal problem while trying to communicate with OSS, "
                    + "such as not being able to access the network.");
            System.out.println("Error Message:" + ce.getMessage());
        }finally {
            //关闭Oss链接
            ossClient.shutdown();
        }
        return null;
    }

    //请求文件存储
    /**
     * type = 1 上传作业附件，教师发布作业需要user_id,course_id
     * type = 2 提交作业附件，学生提交作业需要user_id,homework_id
     * type = 3 上传资料文件，教师或学生上传文件-> user_id, course_id
     * 因此公共参数 user_id 和 id,type
     * 直接传递对象参数
     */
    @RequestMapping("oss/uploadFile")
    public Result uploadFile(@RequestBody (required =false) JSONObject param) throws Exception {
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
            String deadline = DateUtils.getTim(jsonObject.getString("deadline"));
            homework.setDeadline(deadline);
            homework.setFk_user_id(Integer.parseInt(jsonObject.getString("user_id")));
            homework.setFk_course_id(Integer.parseInt(jsonObject.getString("id")));
//            System.out.println(homework);
            //添加之前先查重
            List<Homework> homeworkList = homeworkService.findReleaseHomework(homework.getFk_user_id(),homework.getFk_course_id());
            for (Homework h:homeworkList) {
                if(AboutSpringUtil.idIsSpringEquals(h.getTitle(),homework.getTitle())){
                    return new Result(1,"作业名称重复，请重新上传！");
                }
            }
            int re = homeworkService.addHomework(homework);
            if(re == 1){
                return new Result(0,"作业创建成功！");
            }
            return new Result(1,"作业创建失败！");
        }else if(AboutSpringUtil.idIsSpringEquals("2",type)){
            SubmitHomework submitHomework = new SubmitHomework();
            submitHomework.setSubmit_path(file_path);
            submitHomework.setSubmit_name(file_name);
            //作业备注
            submitHomework.setNote(jsonObject.getString("note"));
            submitHomework.setFk_user_id(Integer.parseInt(jsonObject.getString("user_id")));
            submitHomework.setFk_homework_id(Integer.parseInt(jsonObject.getString("id")));
//            System.out.println(submitHomework);
            Result re = submitHomeworkService.addSubmitHomework(submitHomework);
            return  re;
        }else if(AboutSpringUtil.idIsSpringEquals("3",type)){
            //文件处理
            Material material = new Material();
            material.setMaterial_path(file_path);
            material.setMaterial_name(file_name);
            material.setMaterial_description(jsonObject.getString("material_description"));
            material.setFk_user_id(Integer.parseInt(jsonObject.getString("user_id")));
            material.setFk_course_id(Integer.parseInt(jsonObject.getString("id")));
//            System.out.println(material);
            if(material.getFk_user_id()==0 || material.getFk_course_id()==0){
                return new Result(1,"信息错误，无法添加！");
            }
            int re = materialService.addMaterialFile(material);
            if(re == 1){
                return  new Result(0,"资料上传成功！");
            }
            //调用方法插入
            return  new Result(1,"资料上传失败！");
        }else if(AboutSpringUtil.idIsSpringEquals("4",type)){
            //更新作业
            SubmitHomework submitHomework = new SubmitHomework();
            submitHomework.setSubmit_path(file_path);
            submitHomework.setSubmit_name(file_name);
            submitHomework.setSubmit_homework_id(Integer.parseInt(jsonObject.getString("id")));
            submitHomework.setNote(jsonObject.getString("note"));
//            System.out.println(submitHomework);
            int re = submitHomeworkService.updateHadSubmitHomework(submitHomework);
            if(re == 1){
                return new Result(0,"更新成功！");
            }
            return new Result(1,"更新失败！");

        }
        return new Result(1,"上传失败，请重新上传！");
    }
}
