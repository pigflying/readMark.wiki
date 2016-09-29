# ReentrantLock

- 基于AQS实现的独占锁

## AQS 全称AbstractQueuedSynchronizer

- ReentrantLock，ReentrantReadWriteLock，ThreadPoolExecutor都是用了AQS

```
private transient volatile Node head;
private transient volatile Node tail;
private volatile int state; //同步状态位，具体获取所是通过此状态来判断的
static final long spinForTimeoutThreshold = 1000L;
private static final Unsafe unsafe = Unsafe.getUnsafe();
private static final long stateOffset;
private static final long headOffset;
private static final long tailOffset;
private static final long waitStatusOffset;
private static final long nextOffset;
```

- AQS中维护了一个链表，Node节点封装了尝试获取锁的线程对象
- spinForTimeoutThreshold： 获取锁的时间阈值，过了就需要阻塞， 其他的操作基于CAS， 确保线程安全

```
AbstractQueuedSynchronizer <- Sync
Sync <- FairSync NonfairSync
```

- 分为公平锁与非公平锁 默认实现的是NonFairSync
- 非公平锁：线程在NonfairSync.lock方法体直接获取锁，成功后退出，否则加入链表中，每次链表中的头部的节点被唤醒尝试获取锁
- 公平锁：不在队列中的线程直接放入到队列中，严格按照FIFO来进行获取锁。