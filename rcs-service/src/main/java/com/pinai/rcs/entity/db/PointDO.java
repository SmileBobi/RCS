package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "t_point")
public class PointDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    //地图id
    private Long mapId;

    //单元格X坐标
    private Integer x;

    //单元格Y坐标
    private Integer y;

    //矩形的长度（X轴）
    private Integer length;

    //矩形的宽度（y轴）
    private Integer width;

    //货仓实际横坐标
    private Integer houseX;

    //货仓实际纵坐标
    private Integer houseY;

    //二维码序列号
    private String qrCode;

    //二维码的方向:无方向0,上1,下2,左4,右8,上下3,上左5,上右9,下左6,下右10,左右12,上下左7,上下右11,上左右13,下左右14,上下左右15
    private Integer direction;

    //0101:AGV单元格，0102:AGV存储区，0103:AGV充电区，0104:AGV障碍区，0201:AMR单元格，0202:AMR存储区，0203:AMR充电区，0204:AMR障碍区，0205:AMR打包区，0301：非地图单元格
    private String type;

    //00：空闲，01：已占用，04：障碍物，05：预占用
    private String state;

    //算法x坐标
    private Integer algoX;

    //算法y坐标
    private Integer algoY;

    public Integer getMapX() {
        return this.x / this.length;
    }

    public Integer getMapY() {
        return this.y / this.width;
    }

}
