/*
SQLyog Community v13.1.7 (64 bit)
MySQL - 8.0.30 : Database - 20220924educationonline
*********************************************************************
*/

/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`20220924educationonline` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `20220924educationonline`;

/*Table structure for table `t_attendance` */

DROP TABLE IF EXISTS `t_attendance`;

CREATE TABLE `t_attendance` (
  `attendance_id` int NOT NULL AUTO_INCREMENT COMMENT '考勤编号',
  `attendance_type` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '0' COMMENT '考勤类型',
  `info` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '考勤信息',
  `attendance_time` int DEFAULT '0' COMMENT '考勤时长',
  `is_end` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '0' COMMENT '是否已经结束',
  `fk_user_id` int DEFAULT NULL COMMENT '考勤发布人',
  `fk_course_id` int DEFAULT NULL COMMENT '考勤所属课程',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deadline` varchar(20) DEFAULT NULL COMMENT '考勤截止日期',
  PRIMARY KEY (`attendance_id`),
  KEY `fk_user_id` (`fk_user_id`),
  KEY `fk_course_id` (`fk_course_id`),
  CONSTRAINT `t_attendance_ibfk_1` FOREIGN KEY (`fk_user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `t_attendance_ibfk_2` FOREIGN KEY (`fk_course_id`) REFERENCES `t_course` (`course_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `t_attendance_chk_1` CHECK ((`is_end` in (_utf8mb4'0',_utf8mb4'1')))
) ENGINE=InnoDB AUTO_INCREMENT=104 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `t_attendance` */

insert  into `t_attendance`(`attendance_id`,`attendance_type`,`info`,`attendance_time`,`is_end`,`fk_user_id`,`fk_course_id`,`create_time`,`update_time`,`deadline`) values 
(91,'0','4945',0,'0',48,31,'2022-10-27 12:02:28','2022-10-27 12:02:28','2022-10-27 14:40:00'),
(92,'0','1445',0,'0',48,31,'2022-10-27 12:02:49','2022-10-27 12:02:49','2022-10-27 16:30:00'),
(93,'0','4618',0,'0',48,31,'2022-10-27 12:03:07','2022-10-27 12:03:07','2022-10-27 18:30:00'),
(95,'0','3801',0,'0',48,31,'2022-10-27 12:03:47','2022-10-27 12:03:47','2022-10-28 08:30:00'),
(96,'0','4154',0,'0',48,31,'2022-10-27 12:04:13','2022-10-27 12:04:13','2022-10-27 08:30:00'),
(97,'0','4772',0,'0',48,31,'2022-10-27 12:04:34','2022-10-27 12:04:34','2022-10-27 10:25:00'),
(98,'0','4493',0,'0',48,31,'2022-10-28 11:08:22','2022-10-28 11:08:22','2022-09-13 00:00:00'),
(99,'0','9989',0,'0',48,31,'2022-10-28 11:08:34','2022-10-28 11:08:34','2022-09-13 00:00:00'),
(100,'0','9622',0,'0',48,31,'2022-10-28 16:12:39','2022-10-28 16:12:39','2022-10-28 18:30:00');

/*Table structure for table `t_course` */

DROP TABLE IF EXISTS `t_course`;

CREATE TABLE `t_course` (
  `course_id` int NOT NULL AUTO_INCREMENT COMMENT '课程编号',
  `course_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '课程名称',
  `course_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '课程加课码',
  `introduce` varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '课程介绍',
  `semester` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '学年',
  `term` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '学期',
  `fk_user_id` int DEFAULT NULL COMMENT '创建人',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`course_id`),
  UNIQUE KEY `course_code` (`course_code`),
  KEY `fk_user_id` (`fk_user_id`),
  CONSTRAINT `t_course_ibfk_1` FOREIGN KEY (`fk_user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `t_course_ibfk_2` FOREIGN KEY (`fk_user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `t_course` */

insert  into `t_course`(`course_id`,`course_name`,`course_code`,`introduce`,`semester`,`term`,`fk_user_id`,`create_time`,`update_time`) values 
(31,'软件工程','QAH6U8CV3ATUD','软件工程是研究和应用如何以系统性的、规范化的、可定量的过程化方法去开发和维护软件，以及如何把经过时间考验而证明正确的管理技术和当前能够得到的最好的技术方法结合起来的学科。它涉及到程序设计语言、数据库、软件开发工具、系统平台、标准、设计模式等方面','2022-2023','第二学期',48,'2022-10-28 14:55:11','2022-10-27 11:39:15'),
(32,'数据结构','VHA9IGCV3AYDJ','数据结构是计算机存储、组织数据的方式。数据结构是指相互之间存在一种或多种特定关系的数据元素的集合。通常情况下，精心选择的数据结构可以带来更高的运行或者存储效率。数据结构往往同高效的检索算法和索引技术有关。','2022-2023','第一学期',48,'2022-10-28 14:55:11','2022-10-27 11:40:38'),
(33,'计算机网络','VVAIWLCV3A3XH','计算机网络是指将地理位置不同的具有独立功能的多台计算机及其外部设备，通过通信线路连接起来，在网络操作系统，网络管理软件及网络通信协议的管理和协调下，实现资源共享和信息传递的计算机系统。 [1] 计算机网络是指将地理位置不同的具有独立功能的多台计算机及其外部设备，通过通信线路连接起来，在网络操作系统，网络管理软件及网络通信协议的管理和协调下，实现资源共享和信息传递的计算机系统。 [1]计算机网络是指将地理位置不同的具有独立功能的多台计算机及其外部设备，通过通信线路连接起来，在网络操作系统，网络管理软件及网络通信协议的管理和协调下，实现资源共享和信息传递的计算机系统。 [1]  计算机网络是指将地理位置不同的具有独立功能的多台计算机及其外部设备，通过通信线路连接起来，在网络操作系统，网络管理软件及网络通信协议的管理和协调下，实现资源共享和信息传递的计算机系统。 [1] 计算机网络是指将地理位置不同的具有独立功能的多台计算机及其外部设备，通过通信线路连接起来，在网络操作系统，网络管理软件及网络通信协议的管理和协调下，实现资源共享和信息传递的计算机系统。 [1]计算机网络是指将地理位置不同的具有独立功能的多台计算机及其外部设备，通过通信线路连接起来，在网络操作系统，网络管理软件及网络通信协议的管理和协调下，实现资源共享和信息传递的计算机系统。 [1]  计算机网络是指将地理位置不同的具有独立功能的多台计算机及其外部设备，通过通信线路连接起来，在网络操作系统，网络管理软件及网络通信协议的管理和协调下，实现资源共享和信息传递的计算机系统。 [1] 计算机网络是指将地理位置不同的具有独立功能的多台计算机及其外部设备，通过通信线路连接起来，在网络操作系统，网络管理软件及网络通信协议的管理和协调下，实现资源共享和信息传递的计算机系统。 [1]计算机网络是指将地理位置不同的具有独立功能的多台计算机及其外部设备，通过通信线路连接起来，在网络操作系统，网络管理软件及网络通信协议的管理和协调下，实现资源共享和信息传递的计算机系统。 [1]  ','2021-2022','全年',48,'2022-10-28 14:55:11','2022-10-27 11:48:45'),
(35,'大学物理','V8AHZ6CV3AB98','LearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLear\nLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLearnphysicsLear','2022-2023','第一学期',48,'2022-10-28 14:55:11','2022-10-28 14:55:11');

/*Table structure for table `t_homework` */

DROP TABLE IF EXISTS `t_homework`;

CREATE TABLE `t_homework` (
  `homework_id` int NOT NULL AUTO_INCREMENT COMMENT '作业编号',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '作业标题',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '作业内容',
  `homework_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '作业文件路径',
  `homework_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '作业文件名称',
  `is_deleted` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '0' COMMENT '作业是否已经被删除',
  `release_time` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '作业发布时间',
  `deadline` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '作业截止时间',
  `fk_user_id` int DEFAULT NULL COMMENT '作业创建人',
  `fk_course_id` int DEFAULT NULL COMMENT '作业所属课程',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`homework_id`),
  KEY `fk_user_id` (`fk_user_id`),
  KEY `fk_course_id` (`fk_course_id`),
  CONSTRAINT `t_homework_ibfk_1` FOREIGN KEY (`fk_user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `t_homework_ibfk_2` FOREIGN KEY (`fk_course_id`) REFERENCES `t_course` (`course_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `t_homework_chk_1` CHECK ((`is_deleted` in (_utf8mb4'0',_utf8mb4'1')))
) ENGINE=InnoDB AUTO_INCREMENT=45 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `t_homework` */

insert  into `t_homework`(`homework_id`,`title`,`content`,`homework_path`,`homework_name`,`is_deleted`,`release_time`,`deadline`,`fk_user_id`,`fk_course_id`,`create_time`,`update_time`) values 
(26,'作业1：举例说明数据、信息及它们之间的关系','数据(Data)是承载信息(Information)的物理符号或称之为载体，而信息是数据的内涵。\n\n例如：我有一条数据表明一位同学的姓名、身高、体重等等，而这中间，这个学生的姓名可称为一条信息，身高可成为一条信息，这些信息组成起来便构成一定的数据。\n\n二者的区别是：数据可以表示信息，但不是任何数据都能表示信息，同一数据也可以有不同的解释。信息是抽象的，同一信息可以有不同的数据表示方式。','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666843101917_02.jpg','02.jpg','0',NULL,'2022-10-30 00:00:00',48,31,'2022-10-27 11:58:22','2022-10-27 11:58:22'),
(27,'作业2','作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容作业2内容','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666843177232_homework06.docx','homework06.docx','0',NULL,'2022-11-05 00:00:00',48,31,'2022-10-27 11:59:37','2022-10-27 11:59:37'),
(28,'作业3','作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容作业3内容','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666843211582_图片.docx','图片.docx','0',NULL,'2022-11-10 00:00:00',48,31,'2022-10-27 12:00:11','2022-10-27 12:00:11'),
(29,'作业4','作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容作业4内容','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666843279343_05.jpg','05.jpg','0',NULL,'2022-11-01 00:00:00',48,31,'2022-10-27 12:01:19','2022-10-27 12:01:19'),
(30,'作业5','作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容作业5内容','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666843308902_14.jpg','14.jpg','0',NULL,'2022-10-29 00:00:00',48,31,'2022-10-27 12:01:48','2022-10-27 12:01:48'),
(31,'作业33','123','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666921648761_02.jpg','02.jpg','0',NULL,'2022-10-12 00:00:00',48,31,'2022-10-28 09:47:29','2022-10-28 09:47:29'),
(32,'作业6','作业6内容','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666942918489_01.jpg','01.jpg','0',NULL,'2022-10-28 00:00:00',48,31,'2022-10-28 15:41:58','2022-10-28 15:41:58'),
(33,'作业7','作业7内容','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666943292897_software-master.zip','software-master.zip','0',NULL,'2022-10-30 00:00:00',48,31,'2022-10-28 15:48:12','2022-10-28 15:48:12'),
(37,'作业','213241232','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666962016899_14.jpg','14.jpg','0',NULL,'2022-10-30 00:00:00',48,31,'2022-10-28 21:00:17','2022-10-28 21:00:17'),
(38,'作业213','213241232','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666962128601_17.jpg','17.jpg','0',NULL,'2022-10-30 00:00:00',48,31,'2022-10-28 21:02:08','2022-10-28 21:02:08');

/*Table structure for table `t_material` */

DROP TABLE IF EXISTS `t_material`;

CREATE TABLE `t_material` (
  `material_id` int NOT NULL AUTO_INCREMENT COMMENT '资料编号',
  `material_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '资料文件名称',
  `material_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '资料文件路径',
  `material_description` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '资料简述',
  `download_number` int DEFAULT '0' COMMENT '下载次数',
  `fk_user_id` int DEFAULT NULL COMMENT '资料上传人',
  `fk_course_id` int DEFAULT NULL COMMENT '资料所属课程',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`material_id`),
  KEY `fk_user_id` (`fk_user_id`),
  KEY `fk_course_id` (`fk_course_id`),
  CONSTRAINT `t_material_ibfk_1` FOREIGN KEY (`fk_user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `t_material_ibfk_2` FOREIGN KEY (`fk_course_id`) REFERENCES `t_course` (`course_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `t_material` */

insert  into `t_material`(`material_id`,`material_name`,`material_path`,`material_description`,`download_number`,`fk_user_id`,`fk_course_id`,`create_time`,`update_time`) values 
(20,'20.png','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666843518781_20.png','文件3',0,48,31,'2022-10-27 12:05:18','2022-10-27 12:05:18'),
(22,'16.png','https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666844188875_16.png','学生上传',0,5,31,'2022-10-27 12:16:28','2022-10-27 12:16:28');

/*Table structure for table `t_submit_homework` */

DROP TABLE IF EXISTS `t_submit_homework`;

CREATE TABLE `t_submit_homework` (
  `submit_homework_id` int NOT NULL AUTO_INCREMENT COMMENT '提交作业编号',
  `grade` decimal(5,2) DEFAULT '0.00' COMMENT '成绩',
  `submit_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '文件路径',
  `submit_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '文件名称',
  `homework_status` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '0' COMMENT '作业状态（0-表示未提交）',
  `note` varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '备注',
  `comments` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '评语',
  `fk_user_id` int DEFAULT NULL COMMENT '作业提交者',
  `fk_homework_id` int DEFAULT NULL COMMENT '作业编号',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`submit_homework_id`),
  KEY `fk_user_id` (`fk_user_id`),
  KEY `fk_homework_id` (`fk_homework_id`),
  CONSTRAINT `t_submit_homework_ibfk_1` FOREIGN KEY (`fk_user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `t_submit_homework_ibfk_2` FOREIGN KEY (`fk_homework_id`) REFERENCES `t_homework` (`homework_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `t_submit_homework` */

insert  into `t_submit_homework`(`submit_homework_id`,`grade`,`submit_path`,`submit_name`,`homework_status`,`note`,`comments`,`fk_user_id`,`fk_homework_id`,`create_time`,`update_time`) values 
(21,89.00,'https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666843611365_01.jpg','01.jpg','0','作业完成1','好',5,26,'2022-10-27 12:06:51','2022-10-28 10:35:32'),
(22,88.00,'https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666844140709_02.jpg','02.jpg','0','作业2提交','良好',5,27,'2022-10-27 12:15:41','2022-10-27 12:17:00'),
(23,0.00,'https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666924944910_01.jpg','01.jpg','0','作业1提交',NULL,2,26,'2022-10-28 10:27:33','2022-10-28 10:42:24'),
(24,92.00,'https://education-online-demo1.oss-cn-guangzhou.aliyuncs.com/edu-online/1666944248488_14.jpg','14.jpg','0','修改了提交的作业2内容','优秀',2,27,'2022-10-28 15:59:30','2022-10-28 16:05:42');

/*Table structure for table `t_user` */

DROP TABLE IF EXISTS `t_user`;

CREATE TABLE `t_user` (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `user_name` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `user_password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `phone` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '手机号',
  `user_role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '学生' COMMENT '角色名称',
  `access` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '0' COMMENT '角色权限',
  `college` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '所属学校',
  `faculty` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '所在院校',
  `user_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户编号',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `real_name` varchar(20) DEFAULT NULL COMMENT '用户真实姓名',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `user_name` (`user_name`),
  UNIQUE KEY `phone` (`phone`),
  CONSTRAINT `t_user_chk_1` CHECK ((`access` in (_utf8mb4'0',_utf8mb4'1',_utf8mb4'2')))
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `t_user` */

insert  into `t_user`(`user_id`,`user_name`,`user_password`,`phone`,`user_role`,`access`,`college`,`faculty`,`user_number`,`create_time`,`update_time`,`real_name`) values 
(2,'张伟','44c7ae54cd6a66284d5c417f5c2d90f4','15893608231','学生','0','广东工业大学','计算机系','3219005768','2022-09-24 21:03:31','2022-10-28 13:40:56','张益达'),
(4,'李明','44c7ae54cd6a66284d5c417f5c2d90f4','15893608244','学生','0','广东工业大学','数学系','3119005678','2022-09-24 21:38:23','2022-10-27 10:49:34','李明'),
(5,'张琪','44c7ae54cd6a66284d5c417f5c2d90f4','15893608245','学生','0','广东工业大学','自动化系','3219005678','2022-09-24 21:38:23','2022-10-27 10:49:33','张琦'),
(6,'赵彤','44c7ae54cd6a66284d5c417f5c2d90f4','15893608246','学生','0','北京大学','考古系','3218778980','2022-09-24 21:38:23','2022-10-27 10:49:32','赵彤'),
(8,'张晓敏','44c7ae54cd6a66284d5c417f5c2d90f4','15768903421','学生','0','电子科技大学','物理系','3118999090','2022-09-28 09:46:59','2022-10-27 10:49:31','张曦'),
(9,'Admin','44c7ae54cd6a66284d5c417f5c2d90f4','15589705789','管理员','2','中山大学','日语系','3214766890','2022-10-01 16:45:09','2022-10-27 10:49:30','李文正'),
(41,'黄倩倩','44c7ae54cd6a66284d5c417f5c2d90f4','15678904567','学生','0','广东工业大学','计算机系','3219006789','2022-10-25 00:45:31','2022-10-27 10:49:25','黄倩倩'),
(42,'宋晓','44c7ae54cd6a66284d5c417f5c2d90f4','13949975151','学生','0','广东工业大学','电工系','3219004755','2022-10-25 00:51:33','2022-10-27 10:49:23','宋晓'),
(43,'高元元','44c7ae54cd6a66284d5c417f5c2d90f4','15678904678','学生','0','广州大学',NULL,NULL,'2022-10-25 15:02:51','2022-10-27 10:49:22',NULL),
(47,'李未','44c7ae54cd6a66284d5c417f5c2d90f4','13659630046','学生','0','安徽工业大学　','农业管理','','2022-10-27 10:45:43','2022-10-27 10:58:57','李祺'),
(48,'李华','44c7ae54cd6a66284d5c417f5c2d90f4','13659630004','教师','1','国防科技大学','计算机系','','2022-10-27 11:35:38','2022-10-27 11:35:38',NULL),
(49,'张霞','44c7ae54cd6a66284d5c417f5c2d90f4','13478679045','学生','0','',NULL,NULL,'2022-10-27 23:50:39','2022-10-27 23:50:39',NULL),
(50,'张晓','44c7ae54cd6a66284d5c417f5c2d90f4','13659630100','学生','0','',NULL,NULL,'2022-10-28 13:21:54','2022-10-28 13:21:54',NULL);

/*Table structure for table `t_user_course` */

DROP TABLE IF EXISTS `t_user_course`;

CREATE TABLE `t_user_course` (
  `user_course_id` int NOT NULL AUTO_INCREMENT COMMENT '用户课程编号',
  `total_grade` decimal(5,2) NOT NULL DEFAULT '0.00' COMMENT '总成绩',
  `fk_user_id` int DEFAULT NULL COMMENT '加入用户编号',
  `fk_course_id` int DEFAULT NULL COMMENT '课程编号',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_course_id`),
  KEY `fk_course_id` (`fk_course_id`),
  KEY `fk_user_id` (`fk_user_id`),
  CONSTRAINT `t_user_course_ibfk_1` FOREIGN KEY (`fk_course_id`) REFERENCES `t_course` (`course_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `t_user_course_ibfk_2` FOREIGN KEY (`fk_user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `t_user_course` */

insert  into `t_user_course`(`user_course_id`,`total_grade`,`fk_user_id`,`fk_course_id`,`create_time`,`update_time`) values 
(30,0.00,2,31,'2022-10-27 11:53:54','2022-10-27 11:53:54'),
(31,0.00,4,31,'2022-10-27 11:54:29','2022-10-27 11:54:29'),
(32,0.00,5,31,'2022-10-27 11:54:53','2022-10-27 11:54:53'),
(33,0.00,6,31,'2022-10-27 11:55:17','2022-10-27 11:55:20'),
(34,0.00,8,31,'2022-10-27 11:55:25','2022-10-27 11:55:25'),
(35,0.00,41,31,'2022-10-27 11:55:29','2022-10-27 11:55:31'),
(36,0.00,42,31,'2022-10-27 11:55:37','2022-10-27 11:55:37'),
(39,0.00,2,35,'2022-10-28 15:15:56','2022-10-28 15:15:56');

/*Table structure for table `t_user_sign` */

DROP TABLE IF EXISTS `t_user_sign`;

CREATE TABLE `t_user_sign` (
  `user_sign_id` int NOT NULL AUTO_INCREMENT COMMENT '用户签到编号',
  `sign_result` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT '旷课' COMMENT '考勤状态',
  `fk_user_id` int DEFAULT NULL COMMENT '签到用户编号',
  `fk_attendance_id` int DEFAULT NULL COMMENT '考勤编号',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`user_sign_id`),
  KEY `fk_user_id` (`fk_user_id`),
  KEY `fk_attendance_id` (`fk_attendance_id`),
  CONSTRAINT `t_user_sign_ibfk_1` FOREIGN KEY (`fk_user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `t_user_sign_ibfk_2` FOREIGN KEY (`fk_attendance_id`) REFERENCES `t_attendance` (`attendance_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `t_user_sign_chk_1` CHECK ((`sign_result` in (_utf8mb4'出勤',_utf8mb4'旷课',_utf8mb4'迟到',_utf8mb4'早退',_utf8mb4'请假')))
) ENGINE=InnoDB AUTO_INCREMENT=96 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

/*Data for the table `t_user_sign` */

insert  into `t_user_sign`(`user_sign_id`,`sign_result`,`fk_user_id`,`fk_attendance_id`,`create_time`,`update_time`) values 
(68,'出勤',2,96,'2022-10-27 12:05:41','2022-10-27 12:05:41'),
(69,'出勤',5,96,'2022-10-27 12:05:45','2022-10-27 12:05:45'),
(70,'迟到',4,96,'2022-10-27 12:05:48','2022-10-27 12:06:10'),
(71,'迟到',6,96,'2022-10-27 12:05:51','2022-10-27 12:05:51'),
(72,'出勤',8,96,'2022-10-27 12:05:53','2022-10-27 12:05:53'),
(73,'出勤',41,96,'2022-10-27 12:05:56','2022-10-27 12:05:56'),
(74,'出勤',42,96,'2022-10-27 12:05:59','2022-10-27 12:05:59'),
(75,'迟到',43,96,'2022-10-27 12:06:02','2022-10-27 12:06:02'),
(76,'出勤',47,96,'2022-10-27 12:06:04','2022-10-27 12:06:04'),
(77,'旷课',5,97,'2022-10-27 12:15:44','2022-10-27 12:15:44'),
(78,'旷课',2,97,'2022-10-27 12:38:03','2022-10-27 12:38:03'),
(79,'旷课',2,91,'2022-10-27 15:24:31','2022-10-27 15:24:31'),
(80,'旷课',2,92,'2022-10-28 11:14:10','2022-10-28 11:14:10'),
(81,'旷课',2,95,'2022-10-28 11:14:10','2022-10-28 11:14:10'),
(82,'旷课',2,93,'2022-10-28 11:14:10','2022-10-28 11:14:10'),
(83,'旷课',2,99,'2022-10-28 11:14:10','2022-10-28 11:14:10'),
(84,'旷课',2,98,'2022-10-28 11:14:10','2022-10-28 11:14:10'),
(87,'请假',2,100,'2022-10-28 16:22:09','2022-10-30 17:49:28'),
(93,'迟到',5,100,'2022-10-30 17:19:59','2022-10-30 17:49:31'),
(94,'旷课',4,100,'2022-10-30 17:48:19','2022-10-30 17:49:34'),
(95,'迟到',6,100,'2022-10-30 17:48:29','2022-10-30 17:49:38');

/*Table structure for table `adminlogin` */

DROP TABLE IF EXISTS `adminlogin`;

/*!50001 DROP VIEW IF EXISTS `adminlogin` */;
/*!50001 DROP TABLE IF EXISTS `adminlogin` */;

/*!50001 CREATE TABLE  `adminlogin`(
 `user_id` int ,
 `user_name` varchar(11) ,
 `user_password` varchar(255) ,
 `phone` varchar(12) ,
 `user_role` varchar(20) ,
 `access` varchar(2) ,
 `college` varchar(255) ,
 `faculty` varchar(255) ,
 `user_number` varchar(20) ,
 `create_time` timestamp ,
 `update_time` timestamp ,
 `real_name` varchar(20) 
)*/;

/*Table structure for table `all_course_attendance_situation_statistic` */

DROP TABLE IF EXISTS `all_course_attendance_situation_statistic`;

/*!50001 DROP VIEW IF EXISTS `all_course_attendance_situation_statistic` */;
/*!50001 DROP TABLE IF EXISTS `all_course_attendance_situation_statistic` */;

/*!50001 CREATE TABLE  `all_course_attendance_situation_statistic`(
 `course_id` int ,
 `teacher_id` int ,
 `student_num` bigint ,
 `attendance_id` int ,
 `create_time` timestamp ,
 `sign_result` varchar(10) ,
 `student_sign_num` bigint ,
 `user_sign_id` int ,
 `rate` decimal(27,4) 
)*/;

/*Table structure for table `attendance_situation_all` */

DROP TABLE IF EXISTS `attendance_situation_all`;

/*!50001 DROP VIEW IF EXISTS `attendance_situation_all` */;
/*!50001 DROP TABLE IF EXISTS `attendance_situation_all` */;

/*!50001 CREATE TABLE  `attendance_situation_all`(
 `attendance_id` int ,
 `attendance_type` varchar(2) ,
 `info` varchar(50) ,
 `attendance_time` int ,
 `is_end` varchar(2) ,
 `fk_user_id` int ,
 `fk_course_id` int ,
 `create_time` timestamp ,
 `update_time` timestamp ,
 `deadline` varchar(20) ,
 `user_sign_id` int ,
 `sign_result` varchar(10) ,
 `sign_time` timestamp ,
 `student_id` int 
)*/;

/*Table structure for table `studentlogin` */

DROP TABLE IF EXISTS `studentlogin`;

/*!50001 DROP VIEW IF EXISTS `studentlogin` */;
/*!50001 DROP TABLE IF EXISTS `studentlogin` */;

/*!50001 CREATE TABLE  `studentlogin`(
 `user_id` int ,
 `user_name` varchar(11) ,
 `user_password` varchar(255) ,
 `phone` varchar(12) ,
 `user_role` varchar(20) ,
 `access` varchar(2) ,
 `college` varchar(255) ,
 `faculty` varchar(255) ,
 `user_number` varchar(20) ,
 `create_time` timestamp ,
 `update_time` timestamp ,
 `real_name` varchar(20) 
)*/;

/*Table structure for table `submithomework_situation_all` */

DROP TABLE IF EXISTS `submithomework_situation_all`;

/*!50001 DROP VIEW IF EXISTS `submithomework_situation_all` */;
/*!50001 DROP TABLE IF EXISTS `submithomework_situation_all` */;

/*!50001 CREATE TABLE  `submithomework_situation_all`(
 `homework_id` int ,
 `title` varchar(50) ,
 `content` varchar(255) ,
 `homework_path` varchar(255) ,
 `homework_name` varchar(50) ,
 `deadline` varchar(20) ,
 `submit_homework_id` int ,
 `grade` decimal(5,2) ,
 `comments` varchar(100) ,
 `submit_path` varchar(255) ,
 `submit_name` varchar(50) ,
 `note` varchar(2048) 
)*/;

/*Table structure for table `teacherlogin` */

DROP TABLE IF EXISTS `teacherlogin`;

/*!50001 DROP VIEW IF EXISTS `teacherlogin` */;
/*!50001 DROP TABLE IF EXISTS `teacherlogin` */;

/*!50001 CREATE TABLE  `teacherlogin`(
 `user_id` int ,
 `user_name` varchar(11) ,
 `user_password` varchar(255) ,
 `phone` varchar(12) ,
 `user_role` varchar(20) ,
 `access` varchar(2) ,
 `college` varchar(255) ,
 `faculty` varchar(255) ,
 `user_number` varchar(20) ,
 `create_time` timestamp ,
 `update_time` timestamp ,
 `real_name` varchar(20) 
)*/;

/*Table structure for table `user_sign_info` */

DROP TABLE IF EXISTS `user_sign_info`;

/*!50001 DROP VIEW IF EXISTS `user_sign_info` */;
/*!50001 DROP TABLE IF EXISTS `user_sign_info` */;

/*!50001 CREATE TABLE  `user_sign_info`(
 `user_sign_id` int ,
 `fk_attendance_id` int ,
 `user_name` varchar(11) ,
 `user_number` varchar(20) ,
 `update_time` timestamp ,
 `sign_result` varchar(10) 
)*/;

/*Table structure for table `user_submit_homework_in_course_info` */

DROP TABLE IF EXISTS `user_submit_homework_in_course_info`;

/*!50001 DROP VIEW IF EXISTS `user_submit_homework_in_course_info` */;
/*!50001 DROP TABLE IF EXISTS `user_submit_homework_in_course_info` */;

/*!50001 CREATE TABLE  `user_submit_homework_in_course_info`(
 `user_name` varchar(11) ,
 `user_number` varchar(20) ,
 `submit_homework_id` int ,
 `grade` decimal(5,2) ,
 `submit_path` varchar(255) ,
 `submit_name` varchar(50) ,
 `homework_status` varchar(2) ,
 `note` varchar(2048) ,
 `comments` varchar(100) ,
 `fk_user_id` int ,
 `fk_homework_id` int ,
 `create_time` timestamp ,
 `update_time` timestamp 
)*/;

/*Table structure for table `users_in_course_info_view` */

DROP TABLE IF EXISTS `users_in_course_info_view`;

/*!50001 DROP VIEW IF EXISTS `users_in_course_info_view` */;
/*!50001 DROP TABLE IF EXISTS `users_in_course_info_view` */;

/*!50001 CREATE TABLE  `users_in_course_info_view`(
 `user_id` int ,
 `user_name` varchar(11) ,
 `phone` varchar(12) ,
 `user_role` varchar(20) ,
 `college` varchar(255) ,
 `faculty` varchar(255) ,
 `user_number` varchar(20) ,
 `real_name` varchar(20) ,
 `total_grade` decimal(5,2) ,
 `course_id` int 
)*/;

/*Table structure for table `v1` */

DROP TABLE IF EXISTS `v1`;

/*!50001 DROP VIEW IF EXISTS `v1` */;
/*!50001 DROP TABLE IF EXISTS `v1` */;

/*!50001 CREATE TABLE  `v1`(
 `course_id` int ,
 `course_name` varchar(50) ,
 `course_code` varchar(255) ,
 `introduce` varchar(2048) ,
 `semester` varchar(10) ,
 `term` varchar(10) ,
 `fk_user_id` int ,
 `create_time` timestamp ,
 `update_time` timestamp ,
 `count(uc.fk_user_id)` bigint 
)*/;

/*Table structure for table `v2` */

DROP TABLE IF EXISTS `v2`;

/*!50001 DROP VIEW IF EXISTS `v2` */;
/*!50001 DROP TABLE IF EXISTS `v2` */;

/*!50001 CREATE TABLE  `v2`(
 `course_id` int ,
 `course_name` varchar(50) ,
 `course_code` varchar(255) ,
 `introduce` varchar(2048) ,
 `semester` varchar(10) ,
 `term` varchar(10) ,
 `fk_user_id` int ,
 `create_time` timestamp ,
 `update_time` timestamp ,
 `student_num` bigint 
)*/;

/*Table structure for table `v3` */

DROP TABLE IF EXISTS `v3`;

/*!50001 DROP VIEW IF EXISTS `v3` */;
/*!50001 DROP TABLE IF EXISTS `v3` */;

/*!50001 CREATE TABLE  `v3`(
 `user_sign_id` int ,
 `fk_attendance_id` int ,
 `sign_result` varchar(10) ,
 `student_sign_num` bigint 
)*/;

/*Table structure for table `v4` */

DROP TABLE IF EXISTS `v4`;

/*!50001 DROP VIEW IF EXISTS `v4` */;
/*!50001 DROP TABLE IF EXISTS `v4` */;

/*!50001 CREATE TABLE  `v4`(
 `course_id` int ,
 `teacher_id` int ,
 `student_num` bigint ,
 `attendance_id` int ,
 `create_time` timestamp 
)*/;

/*Table structure for table `v5` */

DROP TABLE IF EXISTS `v5`;

/*!50001 DROP VIEW IF EXISTS `v5` */;
/*!50001 DROP TABLE IF EXISTS `v5` */;

/*!50001 CREATE TABLE  `v5`(
 `course_id` int ,
 `teacher_id` int ,
 `student_num` bigint ,
 `attendance_id` int ,
 `sign_result` varchar(10) ,
 `student_sign_num` bigint ,
 `user_sign_id` int 
)*/;

/*View structure for view adminlogin */

/*!50001 DROP TABLE IF EXISTS `adminlogin` */;
/*!50001 DROP VIEW IF EXISTS `adminlogin` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `adminlogin` AS select `t_user`.`user_id` AS `user_id`,`t_user`.`user_name` AS `user_name`,`t_user`.`user_password` AS `user_password`,`t_user`.`phone` AS `phone`,`t_user`.`user_role` AS `user_role`,`t_user`.`access` AS `access`,`t_user`.`college` AS `college`,`t_user`.`faculty` AS `faculty`,`t_user`.`user_number` AS `user_number`,`t_user`.`create_time` AS `create_time`,`t_user`.`update_time` AS `update_time`,`t_user`.`real_name` AS `real_name` from `t_user` where ((`t_user`.`user_role` like '管理员') and (`t_user`.`access` = '2')) */;

/*View structure for view all_course_attendance_situation_statistic */

/*!50001 DROP TABLE IF EXISTS `all_course_attendance_situation_statistic` */;
/*!50001 DROP VIEW IF EXISTS `all_course_attendance_situation_statistic` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `all_course_attendance_situation_statistic` AS select `v4`.`course_id` AS `course_id`,`v4`.`teacher_id` AS `teacher_id`,`v4`.`student_num` AS `student_num`,`v4`.`attendance_id` AS `attendance_id`,`v4`.`create_time` AS `create_time`,`v3`.`sign_result` AS `sign_result`,`v3`.`student_sign_num` AS `student_sign_num`,`v3`.`user_sign_id` AS `user_sign_id`,((`v3`.`student_sign_num` * 100) / `v4`.`student_num`) AS `rate` from (`v3` join `v4`) where (`v4`.`attendance_id` = `v3`.`fk_attendance_id`) */;

/*View structure for view attendance_situation_all */

/*!50001 DROP TABLE IF EXISTS `attendance_situation_all` */;
/*!50001 DROP VIEW IF EXISTS `attendance_situation_all` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `attendance_situation_all` AS select `a`.`attendance_id` AS `attendance_id`,`a`.`attendance_type` AS `attendance_type`,`a`.`info` AS `info`,`a`.`attendance_time` AS `attendance_time`,`a`.`is_end` AS `is_end`,`a`.`fk_user_id` AS `fk_user_id`,`a`.`fk_course_id` AS `fk_course_id`,`a`.`create_time` AS `create_time`,`a`.`update_time` AS `update_time`,`a`.`deadline` AS `deadline`,`b`.`user_sign_id` AS `user_sign_id`,`b`.`sign_result` AS `sign_result`,`b`.`create_time` AS `sign_time`,`b`.`fk_user_id` AS `student_id` from (`t_attendance` `a` left join `t_user_sign` `b` on((`a`.`attendance_id` = `b`.`fk_attendance_id`))) */;

/*View structure for view studentlogin */

/*!50001 DROP TABLE IF EXISTS `studentlogin` */;
/*!50001 DROP VIEW IF EXISTS `studentlogin` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `studentlogin` AS select `t_user`.`user_id` AS `user_id`,`t_user`.`user_name` AS `user_name`,`t_user`.`user_password` AS `user_password`,`t_user`.`phone` AS `phone`,`t_user`.`user_role` AS `user_role`,`t_user`.`access` AS `access`,`t_user`.`college` AS `college`,`t_user`.`faculty` AS `faculty`,`t_user`.`user_number` AS `user_number`,`t_user`.`create_time` AS `create_time`,`t_user`.`update_time` AS `update_time`,`t_user`.`real_name` AS `real_name` from `t_user` where ((`t_user`.`user_role` like '学生') and (`t_user`.`access` = '0')) */;

/*View structure for view submithomework_situation_all */

/*!50001 DROP TABLE IF EXISTS `submithomework_situation_all` */;
/*!50001 DROP VIEW IF EXISTS `submithomework_situation_all` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `submithomework_situation_all` AS select `h`.`homework_id` AS `homework_id`,`h`.`title` AS `title`,`h`.`content` AS `content`,`h`.`homework_path` AS `homework_path`,`h`.`homework_name` AS `homework_name`,`h`.`deadline` AS `deadline`,`sh`.`submit_homework_id` AS `submit_homework_id`,`sh`.`grade` AS `grade`,`sh`.`comments` AS `comments`,`sh`.`submit_path` AS `submit_path`,`sh`.`submit_name` AS `submit_name`,`sh`.`note` AS `note` from (`t_homework` `h` left join `t_submit_homework` `sh` on((`h`.`homework_id` = `sh`.`fk_homework_id`))) */;

/*View structure for view teacherlogin */

/*!50001 DROP TABLE IF EXISTS `teacherlogin` */;
/*!50001 DROP VIEW IF EXISTS `teacherlogin` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `teacherlogin` AS select `t_user`.`user_id` AS `user_id`,`t_user`.`user_name` AS `user_name`,`t_user`.`user_password` AS `user_password`,`t_user`.`phone` AS `phone`,`t_user`.`user_role` AS `user_role`,`t_user`.`access` AS `access`,`t_user`.`college` AS `college`,`t_user`.`faculty` AS `faculty`,`t_user`.`user_number` AS `user_number`,`t_user`.`create_time` AS `create_time`,`t_user`.`update_time` AS `update_time`,`t_user`.`real_name` AS `real_name` from `t_user` where ((`t_user`.`user_role` like '教师') and (`t_user`.`access` = '1')) */;

/*View structure for view user_sign_info */

/*!50001 DROP TABLE IF EXISTS `user_sign_info` */;
/*!50001 DROP VIEW IF EXISTS `user_sign_info` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `user_sign_info` AS select `us`.`user_sign_id` AS `user_sign_id`,`us`.`fk_attendance_id` AS `fk_attendance_id`,`u`.`user_name` AS `user_name`,`u`.`user_number` AS `user_number`,`us`.`update_time` AS `update_time`,`us`.`sign_result` AS `sign_result` from (`t_user_sign` `us` join `t_user` `u`) where (`us`.`fk_user_id` = `u`.`user_id`) */;

/*View structure for view user_submit_homework_in_course_info */

/*!50001 DROP TABLE IF EXISTS `user_submit_homework_in_course_info` */;
/*!50001 DROP VIEW IF EXISTS `user_submit_homework_in_course_info` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `user_submit_homework_in_course_info` AS select `u`.`user_name` AS `user_name`,`u`.`user_number` AS `user_number`,`sh`.`submit_homework_id` AS `submit_homework_id`,`sh`.`grade` AS `grade`,`sh`.`submit_path` AS `submit_path`,`sh`.`submit_name` AS `submit_name`,`sh`.`homework_status` AS `homework_status`,`sh`.`note` AS `note`,`sh`.`comments` AS `comments`,`sh`.`fk_user_id` AS `fk_user_id`,`sh`.`fk_homework_id` AS `fk_homework_id`,`sh`.`create_time` AS `create_time`,`sh`.`update_time` AS `update_time` from (`t_submit_homework` `sh` join `t_user` `u`) where (`u`.`user_id` = `sh`.`fk_user_id`) */;

/*View structure for view users_in_course_info_view */

/*!50001 DROP TABLE IF EXISTS `users_in_course_info_view` */;
/*!50001 DROP VIEW IF EXISTS `users_in_course_info_view` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `users_in_course_info_view` AS select `u`.`user_id` AS `user_id`,`u`.`user_name` AS `user_name`,`u`.`phone` AS `phone`,`u`.`user_role` AS `user_role`,`u`.`college` AS `college`,`u`.`faculty` AS `faculty`,`u`.`user_number` AS `user_number`,`u`.`real_name` AS `real_name`,`uc`.`total_grade` AS `total_grade`,`uc`.`fk_course_id` AS `course_id` from (`t_user` `u` join `t_user_course` `uc`) where (`u`.`user_id` = `uc`.`fk_user_id`) */;

/*View structure for view v1 */

/*!50001 DROP TABLE IF EXISTS `v1` */;
/*!50001 DROP VIEW IF EXISTS `v1` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v1` AS select `c`.`course_id` AS `course_id`,`c`.`course_name` AS `course_name`,`c`.`course_code` AS `course_code`,`c`.`introduce` AS `introduce`,`c`.`semester` AS `semester`,`c`.`term` AS `term`,`c`.`fk_user_id` AS `fk_user_id`,`c`.`create_time` AS `create_time`,`c`.`update_time` AS `update_time`,count(`uc`.`fk_user_id`) AS `count(uc.fk_user_id)` from (`t_course` `c` left join `t_user_course` `uc` on(((`c`.`course_id` = `uc`.`fk_course_id`) or (`uc`.`fk_course_id` is null)))) group by `c`.`course_id` */;

/*View structure for view v2 */

/*!50001 DROP TABLE IF EXISTS `v2` */;
/*!50001 DROP VIEW IF EXISTS `v2` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v2` AS select `c`.`course_id` AS `course_id`,`c`.`course_name` AS `course_name`,`c`.`course_code` AS `course_code`,`c`.`introduce` AS `introduce`,`c`.`semester` AS `semester`,`c`.`term` AS `term`,`c`.`fk_user_id` AS `fk_user_id`,`c`.`create_time` AS `create_time`,`c`.`update_time` AS `update_time`,count(`uc`.`fk_user_id`) AS `student_num` from (`t_course` `c` join `t_user_course` `uc`) where (`c`.`course_id` = `uc`.`fk_course_id`) group by `c`.`course_id` */;

/*View structure for view v3 */

/*!50001 DROP TABLE IF EXISTS `v3` */;
/*!50001 DROP VIEW IF EXISTS `v3` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v3` AS select `t_user_sign`.`user_sign_id` AS `user_sign_id`,`t_user_sign`.`fk_attendance_id` AS `fk_attendance_id`,`t_user_sign`.`sign_result` AS `sign_result`,count(`t_user_sign`.`fk_user_id`) AS `student_sign_num` from `t_user_sign` group by `t_user_sign`.`fk_attendance_id`,`t_user_sign`.`sign_result` */;

/*View structure for view v4 */

/*!50001 DROP TABLE IF EXISTS `v4` */;
/*!50001 DROP VIEW IF EXISTS `v4` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v4` AS select `v2`.`course_id` AS `course_id`,`v2`.`fk_user_id` AS `teacher_id`,`v2`.`student_num` AS `student_num`,`a`.`attendance_id` AS `attendance_id`,`a`.`create_time` AS `create_time` from (`v2` join `t_attendance` `a`) where (`v2`.`course_id` = `a`.`fk_course_id`) */;

/*View structure for view v5 */

/*!50001 DROP TABLE IF EXISTS `v5` */;
/*!50001 DROP VIEW IF EXISTS `v5` */;

/*!50001 CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v5` AS select `v4`.`course_id` AS `course_id`,`v4`.`teacher_id` AS `teacher_id`,`v4`.`student_num` AS `student_num`,`v4`.`attendance_id` AS `attendance_id`,`v3`.`sign_result` AS `sign_result`,`v3`.`student_sign_num` AS `student_sign_num`,`v3`.`user_sign_id` AS `user_sign_id` from (`v3` join `v4`) where (`v4`.`attendance_id` = `v3`.`fk_attendance_id`) */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
