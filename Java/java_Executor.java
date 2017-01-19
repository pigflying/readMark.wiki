# java 线程池

## Executor框架

- [简介](http://blog.csdn.net/ns_code/article/details/17465497)
- [java8-Executor](http://winterbe.com/posts/2015/04/07/java8-concurrency-tutorial-thread-executor-examples/)

### 接口（I）、抽象类（AC）、实现类（C） 以及部分说明

> 接口（I）

```
Executor(I) 【void execute(Runnable command)】

ExecutorService（I）【一个提供管理线程同步执行任务方法的类，shutdown（）等】
	Executor(I)

ThreadFactory（I） 线程池 【newThread方法】

Delayed（I）

Future（I）

ScheduledFuture（I）
	Delayed（I）
	Future（I）

ScheduledExecutorService（I）
	ExecutorService（I）
```

> 抽象类（AC）

```
AbstractExecutorService(AC)【提供ExecutorService默认实现方法】
	ExecutorService（I）

```

> 实现类（C）

```
Executors(C) 【提供Executor,ExecutorService,ScheduledExecutorService,ThreadFactory类的工厂以及工具类】

ForkJoinPool(C)【一个为执行ForkJoinTask而生的ExecutorService,ForkJoinPool提供了对于来自非ForkJoinTask客户端的提交的管理和监控操作】
	AbstractExecutorService(AC)

ThreadPoolExecutor(C)【通常使用Executors工厂方法提供的配置，根据配置，ExecutorService可能使用一个或者多个线程来执行每一个提交的任务】
	AbstractExecutorService(AC)

ScheduledThreadPoolExecutor（C）
	ThreadPoolExecutor（C）
	ScheduledExecutorService（I）

```

### 说明

> ThreadPoolExecutor

- 自定义线程池
- corePoolSize,maxinumPoolSize,keepAliveTime，TimeUnit（空闲线程存活时间）,BlockingQueue（task队列）,RejectedExecutionHandler（队列溢出的处理）
- 执行一个任务，如果pool中的线程数小于corePoolSize，会创建新的线程来执行任务（即使存在空闲线程），如果pool中的线程数大于corePoolSize，会将任务放到Queue中，根据FIFO，来获取执行，
如果Queue满了，会创建新的线程来执行（线程数小于maxinumPoolSize），如果线程、Queue都到达上线就执行RejectedExecutionHandler或者抛出异常（RejectedExecutionException）！
- 如果存在大于corePoolSize的空闲线程超过keepAliveTime时间，也会被回收的
- WorkQueue一般使用三种队列

```
SynchronousQueue 【对应的executors中的方法 - newCachedThreadPool】
ArrayBlockingQueue 【对应的executors中的方法 - 很少会用到】
LinkedBlockingQueue 【对应的executors中的方法 - newSingleThreadExecutor，newFixedThreadPool】
```