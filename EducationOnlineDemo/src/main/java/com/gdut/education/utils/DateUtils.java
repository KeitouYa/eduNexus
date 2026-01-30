package com.gdut.education.utils;

/**
 * @Classname TimeChange
 * @Description TODO
 * @Author 吴明慧
 * @Date 2022/10/20 13:15
 * @Version 1.0
 */

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * 日期处理
 */
public class DateUtils {
        public static String getTim(String gmt) throws Exception{
        Date date = null;
        // ISO 8601 slightly modified */"yyyy-MM-dd'T'HH:mm:ss'Z'",
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'.000Z'");
        // 2019-05-21T08:44:00.000Z 对应的时间格式 yyyy-MM-dd'T'HH:mm:ss'Z'
        date = sdf.parse(gmt);
//        System.out.println("UTC时间："+date);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR,calendar.get(Calendar.HOUR)+8);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Date date1 = calendar.getTime();
        String date2 = simpleDateFormat.format(calendar.getTime());
        System.out.println("北京时间："+date2);
        return date2;
    }

   public static int getTimeNum(String time){
       //获取时间戳
       SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
       Date date = null;
       try {
           date = simpleDateFormat.parse(time);
       } catch (ParseException e) {
           e.printStackTrace();
       }
       return (int) (date.getTime()/1000); //获取时间戳以ms为单位
   }

        public static void main(String[] args) throws Exception {
                System.out.println(System.currentTimeMillis());
            System.out.println(DateUtils.getTim("2019-05-21T08:44:00.000Z"));
        }

}
