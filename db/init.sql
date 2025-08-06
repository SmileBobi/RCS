
-- 字典表
drop table if exists t_sys_dict;
create table t_sys_dict (
    id int auto_increment,
    dict_code varchar(32) not null comment '字典编码',
    dict_name varchar(64) not null comment '字典名称',
    description varchar(255) null comment '描述',
    create_user varchar(32) null comment '创建人',
    create_time datetime null comment '创建时间',
    update_user varchar(32) null comment '修改人',
    update_time datetime null comment '修改时间',
    constraint t_sys_dict_pk
        primary key (id)
) comment '字典表';

create unique index t_sys_dict_dict_code_uindex
	on t_sys_dict (dict_code);

alter table t_sys_dict
    add constraint t_sys_dict_code
        unique (dict_code);

-- 字典项表
drop table if exists t_sys_dict_item;
create table t_sys_dict_item
(
    id int auto_increment,
    dict_id int not null comment '字典ID',
    item_code varchar(32) not null comment '字典项编码',
    item_name varchar(64) not null comment '字典项名称',
    create_user varchar(32) null comment '创建人',
    create_time datetime null comment '创建时间',
    update_user varchar(32) null comment '修改人',
    update_time datetime null comment '修改时间',
    constraint t_sys_dict_item_pk
        primary key (id)
) comment '字典项表';