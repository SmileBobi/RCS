package com.pinai.rcs.constant;

/**
 * 小车状态类型说明
 *
 * @author 18089783
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 **/
public class VehicleStateInfo {

    /**
     * 未知状态，连接不上小车
     */
    public static final String UNKNOW = "unknow";

    /**
     * 小车空闲状态
     */
    public static final String IDLE = "idle";

    /**
     * 小车执行任务中
     */
    public static final String EXECUTING = "executing";

    /**
     * 小车充电中
     */
    public static final String CHARGING = "charging";

    /**
     * 小车待充电中
     */
    public static final String NEED_CHARGING = "needCharge";

    /**
     * 小车错误状态,异常
     */
    public static final String ERROR = "error";

    /**
     * 小车未启用，挂机
     */
    public static final String ONHOOK = "onhook";

    /**
     * 小车维护
     */
    public static final String MAINTAIN = "maintain";

    /**
     * 小车待维护
     */
    public static final String NEED_MAINTAIN = "needMaintain";

    /**
     * 小车报废
     */
    public static final String SCRAP = "scrap";

    /**
     * 小车暂停
     */
    public static final String PAUSE = "pause";
}
