# Zookeeper-分布式服务框架（管理分布式环境中的数据，http://www.ibm.com/developerworks/cn/opensource/os-cn-zookeeper/index.html）

- 主要是用来维护和监控一个目录节点树种存储的数据状态，所有操作zookeeper的也和操作目录节点树大体一样

## 基本点

> 单机模式

```
tickTime: 服务器之间，服务器与客户端之间维持心跳的时间间隔
dataDir: Zookeeper保存数据的目录，默认情况下日志文件也保存到这里
clientPort: 客户端连接服务器的端口（可以通过netstat – ano命令查看是否已经在监听了）
```

> 集群模式

- 基本参数配置

```
initLimit: Zookeeper接受客户端初始化链接服务能接受的最长心跳次数
syncLimit: Leader与Follower之间发送消息，请求和应答时间长度，最长不能超过tickTime时间
```

- 数据模型（类文件系统）

```
/
	/NameService
		/Server1
		/Server1
	/Configuration
	/GroupMembers
		/Member1
		/Member2
	/Apps
		/App1
		/App2

说明：

A. 每一个子目录如NameService被称作为znode（有唯一路径标识），
B. znode可以有版本号、可以自动编号、可以被监控、可以是临时节点
```

## 使用场景

> 客户端连接服务器

```
通过创建一个org.apache.zookeeper.Zookeeper的一个实例对象，来调用这个类提供的接口与服务器交互

方法      

Stringcreate(String path, byte[] data, List<ACL> acl, CreateMode createMode)  

描述

创建一个给定的目录节点 path, 并给它设置数据，CreateMode 标识有四种形式的目录节点，分别是 PERSISTENT：持久化目录节点，这个目录节点存储的数据不会丢失；PERSISTENT_SEQUENTIAL：顺序自动编号的目录节点，这种目录节点会根据当前已近存在的节点数自动加 1，然后返回给客户端已经成功创建的目录节点名；EPHEMERAL：临时目录节点，一旦创建这个节点的客户端与服务器端口也就是 session 超时，这种节点会被自动删除；EPHEMERAL_SEQUENTIAL：临时自动编号节点

```

> 统一命名服务

- 将有层次的目录结构关联到一定资源上

> 配置管理（分布式系统中）

- 将配置信息放到某个目录节点中，所有需要此信息的应用机器监控配置信息的变化状态
- 一旦配置信息发生了变化，每台应用机器就会收到Zookeeper的通知，进而获取最新的配置信息

> 集群管理

- 集群的管理

```
每一个Server都创建一个EPHEMERAL类型的目录节点，并且监控父目录下面的所有Children，并且设置watch为true进行监控，如果创建EPHEMERAL的server死去了
那么临时文件也会被删除，就触发Children的Watch方法
```

- Leader Election（必须有一个总管，管理所有的机器，随时预警，如果总管挂了呢？选择新的总管）

```
与集群管理类似，不过创建EPHEMERAL_SEQUENTIAL文件，选择标号最小的那个Server
```

> 共享锁

```
通过创建EPHEMERAL_SEQUENTIAL目录节点，并且通过getChildren方法来判断列表中最小的节点是不是自己创建的，如果是，那就获得锁，取消锁，只需要删除自己前面
创建的目录节点就行了。如果不是，调用exists方法并监控Zookeeper上目录节点列表的变化。
```

> 队列管理

- 可以处理下面两种类型的队列

```
1. 当一个队列的成员都到齐时，这个队列才可用。
2. FIFO队列，例如实现生产者消费者模型。
```

- 第一种实现思路

```
通过检查指定目录下的所有节点个数是否等于指定个数（通过member_i的i进行判断），如果相等，就创建/synchronizing/start（相当于一个表示），
否则等待/synchronizing/start的出现。
```

- 第二种队列的思路

```
元素加入队列时，在特定的目录下创建 SEQUENTIAL 类型的子目录 /queue_i，保证所有加入的元素都是有编号的，出队列时获取其中最小的一个就保证FIFO了。
```
