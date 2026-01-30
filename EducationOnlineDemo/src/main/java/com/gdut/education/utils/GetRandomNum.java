package com.gdut.education.utils;

import java.util.Random;

/**
 * @Classname GetRandomNum
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/21 9:05
 * @Version 1.0
 */
public class GetRandomNum {
    @org.junit.Test
    public void testRandom(){
//        String msg="您的注册码为%s,谢谢注册!";
//        //1.
//        System.out.println("Math.random得到小数");
//        System.out.println(Math.round((Math.random()+1) * 1000));
        //2.
//        System.out.println("Random");
//        System.out.println(new Random().nextInt(9999));
//        //3.获取字符号串形式
//        System.out.println("字符串前面补0的话就这样String.format");
//        System.out.println(String.format("%04d",new Random().nextInt(9999)));
    }

    //获取信息
    public static String getRandom(){
        return String.format("%04d",new Random().nextInt(9999));
    }

}
