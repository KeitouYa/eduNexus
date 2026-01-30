package com.gdut.education.utils;

/**
 * @Classname AboutSpringUtil
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/9/25 11:35
 * @Version 1.0
 */
public class AboutSpringUtil {
    static public Boolean idIsSpringEquals(String s1,String s2){
        if (s2==null){
            return false;
        }
        if(!s1.isEmpty()&&!s2.isEmpty()){
            if(s1.equals(s2)){
                return true;
            }
        }
        return false;
    }

    public  static boolean isEmpty(String str){
        if (str == "" || str == null || str.isEmpty()){
            return true;
        }
        return false;
    }

}
