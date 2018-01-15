# Spring事务管理

## Spring事务 [blog](http://www.hollischuang.com/archives/1678)

> 从事务管理的角度区分，事务分为本地事务、全局事务

```
全局事务：资源管理器管理和协调的事务，可以跨越多个数据库和进程。资源管理器一般使用 XA 二阶段提交协议与“企业信息系统”(EIS) 或数据库进行交互。 
本地事务：在单个 EIS 或数据库的本地并且限制在单个进程内的事务。本地事务不涉及多个数据来源。 
```

## DataSourceTransactionManager 数据源事务管理

- 提供单个的javax.sql.DataSource事务管理，用于Spring JDBC抽象框架，Ibatis或者MyBatis框架的事务管理

```
A. PlatformTransactionManager - spring的事务框架核心接口

commit(TransactionStatus status - 提交
rollback(TransactionStatus status)) - 回滚

B. ResourceTransactionManager extends PlatformTransactionManager - 本地的资源管理

getResourceFactory() - 获取resource factory

C. AbstractPlatformTransactionManager implements PlatformTransactionManager, Serializable - 抽象事务管理平台

- getTransaction（TransactionDefinition definition）- 获取事务状态根据spring定义的事务隔离级别
- handleExistingTransaction 创建一个事务

D TransactionDefinition - 事务的定义

- 定义隔离级别、事务传播、事务超时时间、只读状态、事务名称。

E. CommonDataSource - 接口定义了DataSource共用的方法

- 读写log，登录超时时间

F. DataSource  extends CommonDataSource - 数据源接口 

- getConnection() 获取连接

G. Connection extends Wrapper, AutoCloseable - 连接接口

- createStatement() - 创建sql执行块
- prepareStatement(sql) - 预编译sql
- prepareCall(sql) - 执行被存储的sql
- nativeSQL -转换sql为系统自己的sql语法
- 接口 CallableStatement PreparedStatement

H. DataSourceTransactionManager extends AbstractPlatformTransactionManager
		implements ResourceTransactionManager, InitializingBean - 数据源事务管理

I. InitializingBean -bean在初始化完所有的属性之后调用的方法

- afterPropertiesSet() - 被BeanFactory初始化完之后，设置所有的属性之后执行的方法
```

### 事务属性

- 传播行为
- 隔离级别
- 回滚规则：遇到那些异常会回滚，默认运行时异常
- 事务超时：超市时钟在事务启动的时候开启，所以只对那些具备可能启动一个新事物的传播行为（PROPAGATION_REQUIRED,PROPAGATION_REQUIRED_NEW,PROPAGATION_NESTED）的犯法来说，才有意义
- 是否只读：事务启动的时候有数据库实施，所以只有对那些具备可能启动一个新事物的传播行为的方法来说，才有意义，数据库可以根据只读特性来做些优化，

### 配置方式

```
isolation	指定事务的隔离级别
propagation	定义事务的传播规则
read-only	指定事务为只读
rollback-for
no-rollback-for	rollback-for指定事务对哪些检查型异常应当回滚而不提交
no-rollback-for指定事务对哪些异常应当继续执行而不回滚
timeout	对于长时间运行的事务定义超时时间

<tx:advice id="txAdvice" transactionmanager="transactionManager">
        <tx:attributes>
            <tx:method name="*" propagation="REQUIRED" read-only="true"/>
        </tx:attributes>
</tx:advice>

@Transaction(propagation=Propagation. REQUIRED,readOnly=true)
public void add(String username){
    //...
}
```
