/*
 Navicat Premium Dump SQL

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80045 (8.0.45)
 Source Host           : localhost:3306
 Source Schema         : crvs

 Target Server Type    : MySQL
 Target Server Version : 80045 (8.0.45)
 File Encoding         : 65001

 Date: 28/06/2026 23:54:44
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `user_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '管理员登录账号',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码',
  `college` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '学院/一级部门',
  `campus` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '校区',
  `major` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '专业/二级部门',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '手机号',
  `status` int NOT NULL COMMENT '状态',
  `virtual_grade` int NOT NULL COMMENT '被授予权限',
  `grade` int NOT NULL COMMENT '权限等级',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES ('20000000', '杨明', '123', '计算机科学与工程学院', '花溪', NULL, '13912340001', 1, 0, 1);
INSERT INTO `admin` VALUES ('20000001', '王芳', '123', '计算机科学与工程学院', '花溪', '', '13912340002', 1, 0, 2);
INSERT INTO `admin` VALUES ('20000002', '李强', '123', '计算机科学与工程学院', '花溪', '计算机技术', '13912340003', 1, 1, 3);
INSERT INTO `admin` VALUES ('20000003', '张丽', '123', '计算机科学与工程学院', '花溪', '计算机技术', '13912340004', 1, 0, 3);
INSERT INTO `admin` VALUES ('20000004', '刘洋', '123', '计算机科学与工程学院', '花溪', '', '13912340005', 1, 0, 2);
INSERT INTO `admin` VALUES ('20000005', '赵静', '123', '计算机科学与工程学院', '花溪', '信息管理', '13912340006', 1, 0, 3);
INSERT INTO `admin` VALUES ('20000006', '周涛', '123', '计算机科学与工程学院', '花溪', '信息管理', '13912340007', 1, 0, 3);
INSERT INTO `admin` VALUES ('20000007', '吴敏', '123', '计算机科学与工程学院', '花溪', '', '13912340008', 1, 0, 2);
INSERT INTO `admin` VALUES ('20000008', '郑磊', '123', '计算机科学与工程学院', '花溪', '大数据', '13912340009', 1, 1, 3);
INSERT INTO `admin` VALUES ('20000009', '孙燕', '123', '计算机科学与工程学院', '花溪', '大数据', '13912340010', 1, 0, 3);
INSERT INTO `admin` VALUES ('20000010', '宋阳', '123', '车辆工程学院', '花溪', NULL, '13912340011', 1, 0, 1);
INSERT INTO `admin` VALUES ('20000011', '林晨', '123', '车辆工程学院', '花溪', '', '13912340012', 1, 0, 2);
INSERT INTO `admin` VALUES ('20000012', '郭峰', '123', '车辆工程学院', '花溪', '车辆工程', '13912340013', 1, 1, 3);
INSERT INTO `admin` VALUES ('20000013', '唐雅', '123', '车辆工程学院', '花溪', '车辆工程', '13912340014', 1, 0, 3);
INSERT INTO `admin` VALUES ('20000014', '冯磊', '123', '化工学院', '两江', NULL, '13912340015', 1, 0, 1);
INSERT INTO `admin` VALUES ('20000015', '韩雪', '123', '化工学院', '两江', '', '13912340016', 1, 0, 2);
INSERT INTO `admin` VALUES ('20000016', '彭博', '123', '化工学院', '两江', '制药', '13912340017', 1, 1, 3);
INSERT INTO `admin` VALUES ('20000017', '曾敏', '123', '化工学院', '两江', '制药', '13912340018', 1, 0, 3);
INSERT INTO `admin` VALUES ('20000018', '蔡琴', '123', '人工智能学院', '两江', NULL, '13912340019', 1, 0, 1);
INSERT INTO `admin` VALUES ('20000019', '魏晨', '123', '人工智能学院', '两江', '', '13912340020', 1, 0, 2);
INSERT INTO `admin` VALUES ('20000020', '蒋欣', '123', '人工智能学院', '两江', '人工智能', '13912340021', 1, 1, 3);
INSERT INTO `admin` VALUES ('20000021', '杜宇', '123', '人工智能学院', '两江', '人工智能', '13912340022', 1, 0, 3);
INSERT INTO `admin` VALUES ('20000022', '苏瑶', '123', '外国语学院', '两江', NULL, '13912340023', 1, 0, 1);
INSERT INTO `admin` VALUES ('20000023', '何健', '123', '外国语学院', '两江', '', '13912340024', 1, 0, 2);
INSERT INTO `admin` VALUES ('20000024', '黄娟', '123', '外国语学院', '两江', '小语种', '13912340025', 1, 1, 3);
INSERT INTO `admin` VALUES ('20000025', '黄峰', '123', '外国语学院', '两江', '小语种', '13912340026', 1, 0, 3);

-- ----------------------------
-- Table structure for car_type
-- ----------------------------
DROP TABLE IF EXISTS `car_type`;
CREATE TABLE `car_type`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of car_type
-- ----------------------------
INSERT INTO `car_type` VALUES (1, '小汽车');
INSERT INTO `car_type` VALUES (2, '中型货车');
INSERT INTO `car_type` VALUES (3, '大型货车');
INSERT INTO `car_type` VALUES (4, '摩托车');
INSERT INTO `car_type` VALUES (5, '新能源汽车');

-- ----------------------------
-- Table structure for carinf
-- ----------------------------
DROP TABLE IF EXISTS `carinf`;
CREATE TABLE `carinf`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `visitor_id` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `plate_number` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `car_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` int NOT NULL,
  `reason` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of carinf
-- ----------------------------
INSERT INTO `carinf` VALUES (1, '15023456789', '渝A66666', '小汽车', 1, NULL);
INSERT INTO `carinf` VALUES (2, '17823456789', NULL, NULL, 1, NULL);
INSERT INTO `carinf` VALUES (3, '13123456789', NULL, NULL, 1, NULL);

-- ----------------------------
-- Table structure for college
-- ----------------------------
DROP TABLE IF EXISTS `college`;
CREATE TABLE `college`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `grade` int NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of college
-- ----------------------------
INSERT INTO `college` VALUES (1, '计算机科学与工程学院', 1);
INSERT INTO `college` VALUES (2, '车辆工程学院', 1);
INSERT INTO `college` VALUES (3, '计算机技术', 2);
INSERT INTO `college` VALUES (4, '信息管理', 2);
INSERT INTO `college` VALUES (5, '花溪', 0);
INSERT INTO `college` VALUES (6, '两江', 0);
INSERT INTO `college` VALUES (7, '车辆工程', 2);
INSERT INTO `college` VALUES (8, '化工学院', 1);
INSERT INTO `college` VALUES (9, '人工智能学院', 1);
INSERT INTO `college` VALUES (10, '外国语学院', 1);
INSERT INTO `college` VALUES (11, '大数据', 2);
INSERT INTO `college` VALUES (12, '制药', 2);
INSERT INTO `college` VALUES (13, '人工智能', 2);
INSERT INTO `college` VALUES (14, '小语种', 2);

-- ----------------------------
-- Table structure for interviewee
-- ----------------------------
DROP TABLE IF EXISTS `interviewee`;
CREATE TABLE `interviewee`  (
  `s_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `college` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `major` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `campus` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `status` int NOT NULL,
  `reason` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`s_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of interviewee
-- ----------------------------
INSERT INTO `interviewee` VALUES ('12202010101', '余思琪', '18211220041', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12202010102', '杜宇航', '18311220042', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12202010103', '叶雨桐', '18411220043', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12202010104', '沈梦瑶', '18711220044', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12202010105', '顾佳怡', '18811220045', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12202010106', '欧阳若曦', '18911220046', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12202010107', '慕容子轩', '19811220047', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12202010108', '尉迟兰馨', '19911220048', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12202010109', '宇文玥', '13011220049', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12202010110', '诸葛小玲', '13111220050', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203030201', '唐雅静', '15211220011', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203030202', '孙晨曦', '15111220012', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203030203', '宋子轩', '15011220013', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203030204', '徐若涵', '15811220014', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203030205', '黄子豪', '15711220015', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203030206', '胡雨桐', '15911220016', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203030207', '朱雨萌', '18211220017', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203030208', '马铭泽', '18311220018', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203030209', '罗海宁', '18411220019', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203030210', '梁嘉怡', '18711220020', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060201', '刘欣怡', '13911220001', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060202', '王浩宇', '13811220002', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060203', '张梓涵', '13711220003', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060204', '陈思琪', '13611220004', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060205', '李俊杰', '13511220005', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060206', '周雨桐', '13411220006', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060207', '吴宇航', '13311220007', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060208', '郑乐怡', '13211220008', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060209', '林明轩', '13111220009', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060210', '郭雨桐', '13011220010', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12203060232', '陈鹏', '15023456789', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('12206050101', '谢梓豪', '18811220021', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12206050102', '韩雨桐', '18911220022', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12206050103', '冯子轩', '19811220023', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12206050104', '董思琪', '19911220024', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12206050105', '袁梦瑶', '13011220025', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12206050106', '邓欣怡', '13111220026', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12206050107', '曹宇航', '13211220027', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12206050108', '彭雨桐', '13311220028', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12206050109', '曾子轩', '13411220029', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12206050110', '蔡雅静', '13511220030', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12209030101', '魏明哲', '13611220031', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12209030102', '程若曦', '13711220032', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12209030103', '吕子涵', '13811220033', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12209030104', '丁雨桐', '13911220034', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12209030105', '沈佳怡', '15011220035', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12209030106', '范宇航', '15111220036', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12209030107', '江雨桐', '15211220037', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12209030108', '苏子轩', '15711220038', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12209030109', '卢雅静', '15811220039', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('12209030110', '蒋明远', '15911220040', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000000', '杨明', '13912340001', '计算机科学与工程学院', NULL, '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000001', '王芳', '13912340002', '计算机科学与工程学院', NULL, '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000002', '李强', '13912340003', '计算机科学与工程学院', '计算机技术', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000003', '张丽', '13912340004', '计算机科学与工程学院', '计算机技术', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000004', '刘洋', '13912340005', '计算机科学与工程学院', NULL, '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000005', '赵静', '13912340006', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000006', '周涛', '13912340007', '计算机科学与工程学院', '信息管理', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000007', '吴敏', '13912340008', '计算机科学与工程学院', NULL, '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000008', '郑磊', '13912340009', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000009', '孙燕', '13912340010', '计算机科学与工程学院', '大数据', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000010', '宋阳', '13912340011', '车辆工程学院', NULL, '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000011', '林晨', '13912340012', '车辆工程学院', NULL, '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000012', '郭峰', '13912340013', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000013', '唐雅', '13912340014', '车辆工程学院', '车辆工程', '花溪', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000014', '冯磊', '13912340015', '化工学院', NULL, '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000015', '韩雪', '13912340016', '化工学院', NULL, '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000016', '彭博', '13912340017', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000017', '曾敏', '13912340018', '化工学院', '制药', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000018', '蔡琴', '13912340019', '人工智能学院', NULL, '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000019', '魏晨', '13912340020', '人工智能学院', NULL, '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000020', '蒋欣', '13912340021', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000021', '杜宇', '13912340022', '人工智能学院', '人工智能', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000022', '苏瑶', '13912340023', '外国语学院', NULL, '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000023', '何健', '13912340024', '外国语学院', NULL, '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000024', '黄娟', '13912340025', '外国语学院', '小语种', '两江', 1, NULL);
INSERT INTO `interviewee` VALUES ('20000025', '萧峰', '13912340026', '外国语学院', '小语种', '两江', 1, NULL);

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `publisher_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `status` int NOT NULL,
  `create_time` datetime NOT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `grade` int NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '必看公告', '1、入校预约须知所有外来车辆及访客入校须提前线上预约，审核通过后方可凭证通行。请如实填写个人、车辆、来访信息，严禁虚假填报。\n2、通行时间说明校园常规可预约通行时段：每日 08:00–20:00。特殊节假日、临时管控时段将限制入校，请合理安排来访时间。\n3、审核相关提示访客提交预约后，需等待对应被访人层级管理员审核。请耐心等待审核结果，紧急来访请联系校内对接人协调。', '20000000', 1, '2026-04-28 14:58:44', '2026-04-28 14:58:44', 1);
INSERT INTO `notice` VALUES (2, '关于。。。。年系统维护通知', '。。。', '20000000', 1, '2026-04-28 14:59:36', '2026-04-28 14:59:36', 2);
INSERT INTO `notice` VALUES (3, '关于车辆停留时间收费标准', '1、30分钟内免费\n2、超出30分钟后按3元/小时收费\n3、不足1小时按一小时计算', '20000000', 1, '2026-04-29 06:54:47', '2026-04-29 06:54:47', 1);

-- ----------------------------
-- Table structure for reservation
-- ----------------------------
DROP TABLE IF EXISTS `reservation`;
CREATE TABLE `reservation`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `visitor_id` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '访客手机号',
  `visitor_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `car_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `plate_number` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `id_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `id_number` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `date` date NOT NULL,
  `start_time` time NOT NULL COMMENT '预约入校开始时间',
  `end_time` time NOT NULL COMMENT '结束时间',
  `campus` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `department` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `s_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `reason` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `college` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `major` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `relative` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `user_id3` varchar(64) CHARACTER SET utf16 COLLATE utf16_general_ci NULL DEFAULT NULL,
  `user_id2` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `audit_time3` datetime NULL DEFAULT NULL,
  `status` int NOT NULL,
  `final_status` int NOT NULL,
  `feedback` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `audit_time2` datetime NULL DEFAULT NULL,
  `pass_time` datetime NULL DEFAULT NULL,
  `left_time` datetime NULL DEFAULT NULL,
  `money` float NULL DEFAULT NULL,
  `create_time` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 66 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of reservation
-- ----------------------------
INSERT INTO `reservation` VALUES (41, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '15:00:00', '19:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '001', '计算机科学与工程学院', '信息管理', '同样', '20000006', '20000001', '2026-05-24 08:09:46', 1, 1, NULL, '2026-05-24 08:11:05', '2026-05-24 16:21:56', '2026-05-24 16:22:10', 0, '2026-05-24 16:08:19');
INSERT INTO `reservation` VALUES (42, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '10:00:00', '19:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '0002', '计算机科学与工程学院', '信息管理', '1111', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-24 08:25:48', '2026-05-24 16:26:17', '2026-05-24 16:37:38', 0, '2026-05-24 16:25:36');
INSERT INTO `reservation` VALUES (43, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '09:00:00', '19:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '123', '计算机科学与工程学院', '信息管理', '123', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-24 08:42:58', '2026-05-24 16:43:20', '2026-05-24 16:43:31', 0, '2026-05-24 16:42:43');
INSERT INTO `reservation` VALUES (44, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '09:02:00', '19:01:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '12313', '计算机科学与工程学院', '信息管理', '一次通过', '20000006', '20000001', '2026-05-24 08:58:34', 1, 1, NULL, '2026-05-24 09:02:56', NULL, NULL, NULL, '2026-05-24 16:57:08');
INSERT INTO `reservation` VALUES (45, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '09:03:00', '19:01:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '123123', '计算机科学与工程学院', '信息管理', '直接通过', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-24 09:03:18', NULL, NULL, NULL, '2026-05-24 16:57:47');
INSERT INTO `reservation` VALUES (46, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-23', '11:00:00', '20:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '123123123', '计算机科学与工程学院', '信息管理', '时间测试', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-24 09:07:52', NULL, NULL, NULL, '2026-05-24 17:07:10');
INSERT INTO `reservation` VALUES (47, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '10:00:00', '20:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '123', '计算机科学与工程学院', '信息管理', '11111111', '20000006', '20000001', '2026-05-24 17:15:11', 1, 1, NULL, '2026-05-24 17:15:43', NULL, NULL, NULL, '2026-05-24 17:14:50');
INSERT INTO `reservation` VALUES (48, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '09:00:00', '22:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '1231232132', '计算机科学与工程学院', '信息管理', '12312', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-24 20:16:35', '2026-05-24 20:17:06', '2026-05-24 20:42:01', 0, '2026-05-24 20:16:01');
INSERT INTO `reservation` VALUES (49, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '08:00:00', '22:00:00', '花溪', '重庆理工大学', '12209030101', '魏明哲', '123', '人工智能学院', '人工智能', NULL, NULL, NULL, NULL, 0, 2, NULL, NULL, NULL, NULL, NULL, '2026-05-24 20:20:58');
INSERT INTO `reservation` VALUES (50, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '08:02:00', '22:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '123', '计算机科学与工程学院', '信息管理', '1111', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-24 20:34:54', '2026-05-24 20:42:20', '2026-05-24 20:42:37', 0, '2026-05-24 20:34:08');
INSERT INTO `reservation` VALUES (51, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '20:00:00', '22:59:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '123123', '计算机科学与工程学院', '信息管理', '111', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-24 21:09:44', '2026-05-24 21:10:21', '2026-05-24 21:10:31', 0, '2026-05-24 21:08:50');
INSERT INTO `reservation` VALUES (52, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '19:00:00', '23:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '1', '计算机科学与工程学院', '信息管理', '123', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-24 21:35:08', '2026-05-24 21:35:33', '2026-05-24 21:35:50', 0, '2026-05-24 21:34:28');
INSERT INTO `reservation` VALUES (53, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-24', '19:00:00', '23:21:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '123', '计算机科学与工程学院', '信息管理', '123', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-24 22:58:24', '2026-05-24 22:58:38', '2026-05-24 23:03:41', 0, '2026-05-24 22:58:05');
INSERT INTO `reservation` VALUES (54, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-25', '12:00:00', '22:01:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '123123', '计算机科学与工程学院', '信息管理', 'qqqqqqq', '20000006', '20000001', '2026-05-25 21:34:50', 1, 1, NULL, '2026-05-25 21:39:12', '2026-05-25 21:40:17', '2026-05-25 21:40:37', 0, '2026-05-25 21:34:32');
INSERT INTO `reservation` VALUES (55, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-26', '09:00:00', '19:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '123', '计算机科学与工程学院', '信息管理', NULL, NULL, NULL, NULL, 0, 2, NULL, NULL, NULL, NULL, NULL, '2026-05-26 14:33:35');
INSERT INTO `reservation` VALUES (56, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161417', '2026-05-26', '09:00:00', '20:00:00', '花溪', '重庆理工大学1', '12203060232', '陈鹏', '123', '计算机科学与工程学院', '信息管理', '123', '20000006', '20000001', '2026-05-26 15:09:28', 1, 1, NULL, '2026-05-26 15:10:40', '2026-05-26 15:14:49', '2026-05-26 15:16:02', 0, '2026-05-26 15:05:36');
INSERT INTO `reservation` VALUES (57, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161417', '2026-05-26', '10:00:00', '18:00:00', '花溪', '重庆理工大学1', '12203060232', '陈鹏', '123', '计算机科学与工程学院', '信息管理', NULL, NULL, '20000001', NULL, 0, 3, '信息错误', '2026-05-26 15:11:28', NULL, NULL, NULL, '2026-05-26 15:07:37');
INSERT INTO `reservation` VALUES (58, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-27', '09:00:00', '20:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '数据测试', '计算机科学与工程学院', '信息管理', '数据测试', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-26 20:47:59', '2026-05-27 11:01:14', '2026-05-27 17:49:02', 21, '2026-05-26 20:45:36');
INSERT INTO `reservation` VALUES (60, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-28', '11:01:00', '14:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '显示测试', '计算机科学与工程学院', '信息管理', NULL, NULL, NULL, NULL, 0, 2, NULL, NULL, NULL, NULL, NULL, '2026-05-26 20:53:08');
INSERT INTO `reservation` VALUES (61, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-28', '08:00:00', '13:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '时段测试', '计算机科学与工程学院', '信息管理', NULL, NULL, NULL, NULL, 0, 2, NULL, NULL, NULL, NULL, NULL, '2026-05-27 11:47:02');
INSERT INTO `reservation` VALUES (62, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-29', '07:00:00', '07:30:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '时段测试', '计算机科学与工程学院', '信息管理', NULL, NULL, NULL, NULL, 0, 2, NULL, NULL, NULL, NULL, NULL, '2026-05-27 11:49:20');
INSERT INTO `reservation` VALUES (63, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-29', '07:00:00', '13:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '时段测试，跨三时段', '计算机科学与工程学院', '信息管理', NULL, NULL, NULL, NULL, 0, 2, NULL, NULL, NULL, NULL, NULL, '2026-05-27 11:53:36');
INSERT INTO `reservation` VALUES (64, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-28', '07:00:00', '13:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '测试', '计算机科学与工程学院', '信息管理', '测试', '20000006', '20000001', '2026-05-27 17:46:59', 1, 1, NULL, '2026-05-27 17:47:14', NULL, NULL, NULL, '2026-05-27 17:46:38');
INSERT INTO `reservation` VALUES (65, '15023456789', '陈鹏', '小汽车', '渝A66666', '身份证', '500241200403161418', '2026-05-27', '10:00:00', '18:00:00', '花溪', '重庆理工大学', '12203060232', '陈鹏', '111', '计算机科学与工程学院', '信息管理', '11', NULL, '20000001', NULL, 0, 1, NULL, '2026-05-27 17:48:20', '2026-05-27 17:48:35', '2026-05-27 17:48:45', 0, '2026-05-27 17:48:08');

-- ----------------------------
-- Table structure for timeconfig
-- ----------------------------
DROP TABLE IF EXISTS `timeconfig`;
CREATE TABLE `timeconfig`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `admin_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `campus` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `start_time` time NOT NULL,
  `end_time` time NOT NULL,
  `type` int NOT NULL,
  `max_daily` int NOT NULL,
  `actual_capacity` int NOT NULL,
  `status` int NOT NULL,
  `begin_date` date NULL DEFAULT NULL,
  `end_date` date NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of timeconfig
-- ----------------------------
INSERT INTO `timeconfig` VALUES (5, '20000000', '花溪', '08:00:00', '20:00:00', 1, 50, 0, 1, NULL, NULL);
INSERT INTO `timeconfig` VALUES (9, '20000000', '两江', '08:00:00', '20:00:00', 1, 50, 0, 1, NULL, NULL);
INSERT INTO `timeconfig` VALUES (17, '20000000', '花溪', '12:00:00', '14:00:00', 3, 0, 0, 0, '2026-05-28', '2026-05-29');
INSERT INTO `timeconfig` VALUES (18, '20000000', '花溪', '07:00:00', '09:00:00', 2, 5, 0, 1, '2026-05-28', '2026-05-29');

-- ----------------------------
-- Table structure for visitorinf
-- ----------------------------
DROP TABLE IF EXISTS `visitorinf`;
CREATE TABLE `visitorinf`  (
  `visitor_id` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '访客账号',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '姓名',
  `status` int NOT NULL,
  `reason` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `create_time` datetime NOT NULL,
  `id_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `id_number` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `department` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`visitor_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of visitorinf
-- ----------------------------
INSERT INTO `visitorinf` VALUES ('13123456789', 'cqut6666', '访客', 0, '有违规', '2026-04-28 19:39:11', NULL, NULL, NULL);
INSERT INTO `visitorinf` VALUES ('15023456789', 'cp123456', '陈鹏', 1, NULL, '2026-04-20 14:38:56', '身份证', '500241200403161418', '重庆理工大学');
INSERT INTO `visitorinf` VALUES ('17823456789', 'cp123456', '王五', 1, NULL, '2026-04-28 19:37:14', NULL, NULL, NULL);

SET FOREIGN_KEY_CHECKS = 1;
