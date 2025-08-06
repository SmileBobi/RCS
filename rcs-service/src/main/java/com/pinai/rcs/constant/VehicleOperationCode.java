package com.pinai.rcs.constant;

public class VehicleOperationCode {
    /**
     * AGV 自身旋转：agv 本机自己单独旋转，托盘不动
     */
    public static final String AGV_ROTATE = "AGV_ROTATE";
    /**
     * 顶升托盘：agv 将货架举起。
     * agv 将货架举起后每个心跳帧信息都有货架相关信息（货架 id 和方向（世界坐标绝对值））
     */
    public static final String LIFTUP = "LIFTUP";
    /**
     * 放下托盘：agv 将货架放下
     */
    public static final String PUTWN = "PUTWN";
    /**
     * 发送路径：初始化 AGV 移动任务，将 agv 移动的起点，
     * 路径中需要转弯的点，终点发给 agv，字段 steps
     */
    public static final String ROUTE = "ROUTE";
    /**
     * 停止，取消当前所有任务
     */
    public static final String STOP = "STOP";

    /**
     * 路径重新规划：重新路径规划后，车辆真实状态会变成空闲，车辆那边的路径会被清除，等待重新的路径
     */
    public static final String REROUTE = "REROUTE";

    /**
     * 移动：agv 执行移动指令中可追加移动指令，新的移动指令覆盖原来保存的
     * 移动指令，坐标字段 x，y。每次移动到二维码上方需要汇报当前位置信息。移动指令全部完成后自动上报里程数相关信息
     */
    public static final String MOVE = "MOVE";
    /**
     * 单独旋转托盘：agv 本机不动，托盘旋转
     */
    public static final String ROTATE_TRAY = "ROTATE_TRAY";
    /**
     * AGV 带着托盘一起旋转：托盘和 agv 一起旋转
     */
    public static final String AGV_ROTATE_WITH_TRAY = "AGV_ROTATE_WITH_TRAY";
    /**
     * 校验：上层系统发送校验指令后，agv 成功完成后汇报任务信息，
     * 返回一个特殊心跳帧信息，此时 verifyTag 为 1，货架二维码 id 和方向的值有效;如果扫描未识别返回 verifyTag 为 2
     */
    public static final String CHECK_TRAY = "CHECK_TRAY";
    /**
     * 充电活动：agv 进行充电，发起命令时告诉 agv 插头朝向
     */
    public static final String CHARGE = "CHARGE";
    /**
     * 停止充电：agv 停止充电
     */
    public static final String STOP_CHARGE = "STOP_CHARGE";
    /**
     * 查询里程数：agv 通过心跳帧上报总里程相关信息。
     * agv 每完成一个完整的移动指令停止后汇报里程信息，如果上层服务发送查询指令则立即上报
     */
    public static final String QUERY_MILEAGE = "QUERY_MILEAGE";

    /**
     * 清除里程数：里程数归零
     */
    public static final String CLEAR_MILEAGE = "CLEAR_MILEAGE";
    /**
     * 暂停：agv 暂停执行当前指令，如果在移动过程中，
     * 则停留在前方最近的一个二维码上方(只能在移动任务中发送)。(有风险)
     */
    public static final String PAUSE = "PAUSE";
    /**
     * 恢复任务，继续执行当前任务
     */
    public static final String RECOVER = "RECOVER";
    /**
     * 查询指令信息：查询 agv 当前执行哪条指令
     */
    public static final String QUERY_PROGRAM = "QUERY_PROGRAM";
    /**
     * 查询类指令（即以 QUERY 开头的指令）并不纳入操作指令，
     * AGV 执行操作指令可以正常执行查询指令，
     * 比如：agv 正在执行顶升指令，发送查询任务指令，
     * 得到的是顶升指令的相关信息
     */
    public static final String QUERY_INSTRUCTION = "QUERY_ INSTRUCTION";
    /**
     * 走弧线指令，agv 将按照弧线移动，具体在指令 steps 中体现，steps 第一
     * 位为起点，第二位为终点，第三位为圆心，例如：
     * "steps":[{x:1150,y:1350},{x:1725,y:3375},{x:2300,y:2117}]，
     * {x:1150,y:1350}是 agv 当前起点，{x:1725,y:3375}是终点，{x:2300,y:2117}
     * 是圆心点。
     */
    public static final String ARC_ROUTE = "ARC_ROUTE";

    public static final String AMR_INITIAL_POSE = "INITIAL_POSE";
}
