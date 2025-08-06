package com.pinai.rcs.entity.db;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * (TWarehouse)表实体类
 *
 * @author makejava
 * @since 2021-06-02 16:12:44
 */
@Data
@TableName("t_warehouse")
@EqualsAndHashCode(callSuper = false)
public class Warehouse implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    //仓库编码
    private String wId;
    //仓库名称
    private String wName;
    //地址编码
    private String cityCode;
    //删除标记。1为保留，0为删除
    private Integer delFlag;
    //创建时间
    private Date createDate;
    //创建人
    private String createUser;
    //修改时间
    private Date updateDate;
    //修改人
    private String updateUser;
}
