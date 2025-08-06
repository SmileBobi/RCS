# 项目结构

```
rcs
├── db                  —— 数据库 SQL 文件
├── rcs-bootstrap       —— 项目启动入口
├── rcs-common          —— 工具类及通用代码
├── rcs-job             —— 定时任务入口
├── rcs-service         —— 功能代码
├── rcs-simulator       —— 车辆仿真系统
└── rcs-web             —— rest接口
```

# 技术选型

- **SpringBoot**
- **MybatisPlus** : ORM 框架，[官网](https://mp.baomidou.com/)
- **Redis**
- **Druid** : 数据库连接池
- **Lombok** : 简化对象封装工具
- **Hutool** : Java 工具类库，[官网](https://hutool.cn/)
- **knife4j** : 接口测试及文档生成工具，[官网](https://doc.xiaominfo.com/knife4j/)
- **Hibernator-Validator** : 参数验证框架
- **mapstruct** : bean转换框架
- .....待完成

# 接口入参

Controller 类入参都需要单独定义，且是 `AbstractRestRequest` 的子类。

如果接口是分页查询接口，则需要继承 `AbstractPageQueryRestRequest` 类； 
其他接口，需要继承 `AbstractRestRequeset`。

# 接口出参

所有接口出参，返回的都是 `RestResponse`。