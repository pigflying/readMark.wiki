# 事务

- 一些简单操作的一个集合

## 特性(ACID)

> Atomicity, Consistency, Isolation, Durability(原子性，一致性，隔离性，持久性)

- A：all or nothing(要么完成，要么什么也不做)
- C：The consistency property ensures that any transaction will bring the database from one valid state to another.（保证数据库从一种状态到另一种状态）
- I：The isolation property ensures that the concurrent execution of transactions results in a system state that would be obtained if transactions were executed sequentially, i.e., one after the other. (事务按顺序提交，对数据库的影响是一致的)
- D：The durability property ensures that once a transaction has been committed, it will remain so, even in the event of power loss, crashes, or errors.（保证事务一旦提交，就永久的存储了，不受缓存、断电、崩溃等影响）

# mysql（http://www.cnblogs.com/zhaoyl/p/4121010.html）

- 默认autocommit、默认Row-Level Lock

## 锁

> Rules for Lock Acquistion(所得规则)
> session持有和释放锁只能自己完成
> 只有【明确】的指定主键(或者索引)，否则Mysql将会执行table lock

### 读锁（Local）（共享）

- 持有读锁的会话（session）可以读取表但是不能写。
- 多个session可以同时获取一张表的读锁
- 其他session能够读取表不需要显示的请求读锁
- 其他session如果执行非冲突的insert语句，也会需要获得lock的。但是，如果你尝试使用外部操作来处理你所有持有锁的服务器是不被允许的。例如InnoDB表，Read Local和Read相同

### 写锁（排他）

- session获取了写锁即可以读也可以写
- 只有获得了写锁的session才有操作标的权限，其他的session必须等到锁被释放
- 锁请求被阻塞，直到获得锁

> Rules for Lock Release

- session能够显示的释放自己所只有的锁
- 如果session已经获得了一个锁，还去请求另外一个锁，如果失败就会隐士的释放掉自己所持有的锁
- 如果session开始了一个事物，如果一个隐士的UNLOCK_Tables被执行，会导致已经获得的锁被释放

## 乐观锁和悲观锁

> 乐观锁

- 定义：假设会发生并发冲突，屏蔽一切可能违反数据完整性的操作。
- 应用：1. 使用自增长的整数表示数据版本号。更新时检查版本号是否与查询的一致，如果不一致就报错。2. 使用时间戳来实现
- mysql中的实现（innoDB）: 在更新的时候一般通过比较version/id/时间戳的字段来实现乐观锁。
- 存在问题：可能出现脏读（多条语句），可以通过使用transaction加上乐观锁来避免，或者使用悲观锁。

> 悲观锁

- 定义：假设不会发生并发冲突，只在提交操作时检查是否违反数据完成性。乐观锁不能解决脏读的问题。
- 应用：需要时会用数据库的锁机制来实现，比如表锁
- mysql(INNodb)：查询的时候通过关键字for update来锁定查询的记录，再进行更新。
- 问题： select …… for update会给记录加锁，导致别的事务不能够更新此记录，但是可以查询（简单的select）

## Mysql隔离级别

> Reed Uncommited

- 可以读取未提交的记录。不会被使用，忽略。

> Read Committed(RC)

> Repeatable Read(RR)

> Serializable

-读加读锁 (S锁)，写加写锁 (X锁)。此级别下，读写冲突，因此并发度急剧下降，在mysql/innodB下不建议使用


## 两阶段锁

- 说的是锁操作分为两个阶段：加锁阶段与解锁阶段，并且保证加锁阶段与解锁阶段不相交
