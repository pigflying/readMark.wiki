# kafka MQ (http://kafka.apache.org/)

## 基本概念(http://www.cnblogs.com/tangr206/articles/2274845.html)

> Producer、Consumer、Topic(可以理解为一个队列)

> Consumer Group

- 用来实现一个topic消息的广播和单播的，一个消息可以有多个CG

```
其实CG就是对用户分组的，这样topic消息可以以不同的姿势发给指定用户
```

> Broker

```
一台kafka服务器就是一个broker。一个集群由多个broker组成。一个broker可以容纳多个topic。
```

> Partition

```
为了扩展，一个大的topic可以分不到多个broker上。kafka只保证按一个partition中的顺序发消息，不保证topic的整体顺序（partition之间的）。
```

> 可靠性（一致性）

```
与其他（ack）的MQ不一样，kafka是通过consumer保证，consumer自己保存状态，可以从broker中获取。
producer有一种异步发送操作，将消息放到内存中，后台批量的发到broker，有丢失消息的风险（内存中的那段时间）。
```

> 扩展性

```
kafka使用zookeeper实现动态扩展的，每一个broker会在zookeeper中注册（topic, partitioner）等信息。
客户端会在zookeeper上注册相关的watcher，一旦zookeeper发生变化，客户端也能够及时调整，这样保证各个broker间自动负载。
```

> 负载均衡

- 分为producer负载，consumer负载

```
producer有一个到当前所有broker的连接池，发消息时，需要决定发到哪个broker。可以通过partitioner来实现。（需要考虑消息的顺序）
```

## 关键技术点

> zero-copy

