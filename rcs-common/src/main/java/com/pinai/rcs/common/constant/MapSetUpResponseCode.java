package com.pinai.rcs.common.constant;

public enum MapSetUpResponseCode implements ResponseCode {
    ENCLOSURE_NAME_EXIST("创建围栏失败，围栏名已存在", 0),
    ENCLOSURE_DEL_FAIL("围栏删除失败",0),
    ENCLOSURE_UPDATE_FAIL("围栏修改失败",0),
    MAP_NAME_EXIST("创建地图失败，地图名已存在", 0),
    MAP_DEL_FAIL("地图删除失败",0),
    MAP_UPDATE_FAIL("地图修改失败",0),
    LINEPATH_NAME_EXIST("创建线路失败，线路名已存在", 0),
    LINEPATH_DEL_FAIL("线路删除失败",0),
    LINEPATH_UPDATE_FAIL("线路修改失败",0),
    FIXEDPOINT_NAME_EXIST("创建固定点失败，固定点名已存在", 0),
    FIXEDPOINT_DEL_FAIL("固定点删除失败",0),
    FIXEDPOINT_DEL_FAIL_USED("该固定点正在使用中，若要删除请先删除线路",0),
    PARKAREA_IS_EXIST("停车区已存在，无法继续创建",0),
    FIXEDPOINT_UPDATE_FAIL("固定点修改失败",0);

    private int initCode = 0;
    private String prefix = "10";

    MapSetUpResponseCode(String message, int args) {
        this.code = formatCode(prefix, initCode++);
        this.message = message;
        this.args = args;
    }

    private String code;
    private String message;
    private int args;

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public int getArgs() {
        return args;
    }
}
