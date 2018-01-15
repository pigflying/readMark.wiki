
# Java中锁

> final

- 最简单异步锁

> volatile

- 保证线程的修改对其他线程可见

> synchronized

- 代码块加锁，锁的信息放到了对象head里面，保证同一时刻只有一个线程执行

> AbsctractQueuedSynchronizer

- 一个为了实现中断锁以及synchronizers相关的框架，依赖于FIFO队列
- 主要功能分为两类：独占功能和共享功能
- QS 全称AbstractQueuedSynchronizer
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

## ReentrantLock

- 基于AQS实现的独占锁
- 通过内部代理类完成具体的操作

```
public void lock() {
    sync.lock();
}
```

- 公平锁：不在队列中的线程直接放入到队列中，严格按照FIFO来进行获取锁。
- 非公平锁：线程在NonfairSync.lock方法体直接获取锁，成功后退出，否则加入链表中，每次链表中的头部的节点被唤醒尝试获取锁
- 这样，就应该有一个标记位state, 用来标记锁(volatile state)有没有被线程拿走，当然还需要维护一个线程安全的队列，用来维护一堆被挂起的线程，以至于锁被归还的时候，可以竞争获取锁了。至于公平非公平锁，唯一的区别就是获取锁的时候是直接去获取，还是先进入队列的问题。

- 尝试获取锁(公平/非)，都会调用基类（AQS）中的acquire，如果没有拿到，就创建一个waiter，放入队列中，中断自己
- 调用栈简单理解就是：子类中的lock -> 父类中的acquire -> 子类重写父类中的tryAcquire

```
public final void acquire(int arg) {
    if (!tryAcquire(arg) &&
        acquireQueued(addWaiter(Node.EXCLUSIVE), arg))
        selfInterrupt();
}
```

- 先看下FairSync中的acquire方法

```
protected final boolean tryAcquire(int acquires) {
	final Thread current = Thread.currentThread(); // 获取当前线程
	int c = getState(); // 获取弗雷中state(上面提到的锁的状态) state==0 说明锁没人用
	if (c == 0) {
        //如果队列中没有其他的线程，说明没有线程正在使用独占锁
        //尝试的获取锁，设置state=1,因为调用地方是写死的1
        //CAS操作保证了，state不会被同时修改
	    if (!hasQueuedPredecessors() &&
	        compareAndSetState(0, acquires)) {
	        // 到这里说明当前线程已经获取到锁，设置独占锁的拥有者，也就是父类中的exclusiveOwnerThread字段
	        setExclusiveOwnerThread(current);
	        return true;
	    }
	}
	else if (current == getExclusiveOwnerThread()) {
		// 锁已经被使用了，而且是当前线程已经获得了，重复获取，ReentrantLock是重入锁，
		// 可以重复Lock,unlock的，只要成对出现，累加acquires到state
	    int nextc = c + acquires;
	    if (nextc < 0)
	        throw new Error("Maximum lock count exceeded");
	    setState(nextc);
	    return true;
	}
	return false;
}
```
- 如果没有拿到锁呢？应该将当前线程放到队列里面
- 尝试将线程放到队列的末尾，如果失败，调用enq进行自旋（无线循环），知道放成功为止

```
private Node addWaiter(Node mode) {
    Node node = new Node(Thread.currentThread(), mode);
    // Try the fast path of enq; backup to full enq on failure
    Node pred = tail;
    if (pred != null) {
        node.prev = pred;
        if (compareAndSetTail(pred, node)) {
            pred.next = node;
            return node;
        }
    }
    enq(node); // 如果没有头节点（head == tail == null），新建一个节点，然后再添加节点，否在在队列尾部添加节点
    return node;
}
```

- 获取失败之后，

```
final boolean acquireQueued(final Node node, int arg) {
    boolean failed = true;
    try {
        boolean interrupted = false;
        for (;;) {
            final Node p = node.predecessor();
            if (p == head && tryAcquire(arg)) { // 如果是头结点，尝试获取
                setHead(node);  // 获取成功之后，删除之前的头结点，此节点将会变成真正意义上的头结点
                p.next = null; // help GC 
                failed = false;
                return interrupted;
            }
            if (shouldParkAfterFailedAcquire(p, node) &&
                parkAndCheckInterrupt()) // 如果需要挂起，借助JUC下面的LockSopport类的静态方法Park挂起当前线程，直到被唤起
                interrupted = true;
        }
    } finally {
        if (failed)
            cancelAcquire(node); //如果异常，移除掉上面添加的节点
    }
}

- waitStatus：存储等待线程的状态（1：取消；-1：等待触发；-2：等待条件；-3：状态需要向后传播；）
```

- 释放锁（FairLock）（ReentrantLock中的unlock => AQS中的release => AQS中的unparkSuccessor）

```
public final boolean release(int arg) {
    if (tryRelease(arg)) {
        Node h = head;
        if (h != null && h.waitStatus != 0)
            unparkSuccessor(h);
        return true;
    }
    return false;
}
```

```
private void unparkSuccessor(Node node) {
    /*
     * If status is negative (i.e., possibly needing signal) try
     * to clear in anticipation of signalling.  It is OK if this
     * fails or if status is changed by waiting thread.
     */
    int ws = node.waitStatus;
    if (ws < 0)
        compareAndSetWaitStatus(node, ws, 0);

    /*
     * Thread to unpark is held in successor, which is normally
     * just the next node.  But if cancelled or apparently null,
     * traverse backwards from tail to find the actual
     * non-cancelled successor.
     */
    Node s = node.next;
    if (s == null || s.waitStatus > 0) {
        s = null;
        for (Node t = tail; t != null && t != node; t = t.prev)
            if (t.waitStatus <= 0)
                s = t;
    }
    if (s != null)
        LockSupport.unpark(s.thread);
}
```

- 非公平锁 默认实现的是NonFairSync，主要有两个地方不一样，加锁和

```
final void lock() {
    if (compareAndSetState(0, 1)) // 先抢占锁，没有获取到再进去队列
        setExclusiveOwnerThread(Thread.currentThread());
    else
        acquire(1);
}
```

## CountDownLatch

- 共享锁，通过await在线程之间共享
- 指定一个计数器的大小，可以被多线程并发减1（countDown），调用（await）方法可以让当前线程等待，等到计数器减为0时会触发所有等待的线程
- 内部静态类Sync继承自AQS，构造函数可以设置Count，也就是AQS中的state
- AQS中的状态state为0，表示获取共享锁成功

```
public CountDownLatch(int count) {
    if (count < 0) throw new IllegalArgumentException("count < 0");
    this.sync = new Sync(count);
}

Sync(int count) {
    setState(count);
}
```

- await方法

```
//CountDownLatch实现的
public void await() throws InterruptedException {
    sync.acquireSharedInterruptibly(1);
}

// AQS共享模式下获取锁、忽略已经中断的线程
public final void acquireSharedInterruptibly(int arg)
        throws InterruptedException {
    if (Thread.interrupted())
        throw new InterruptedException();
    if (tryAcquireShared(arg) < 0)
        doAcquireSharedInterruptibly(arg);
}

//AQS留给子类实现的获取共享锁
protected int tryAcquireShared(int acquires) {
    return (getState() == 0) ? 1 : -1;
}

// AQS中获取共享锁，队列中的节点（存储了waitState和Thread两个字段）
private void doAcquireSharedInterruptibly(int arg)
    throws InterruptedException {
    final Node node = addWaiter(Node.SHARED); //设置共享锁，如果不存在头结点，new一个Node
    boolean failed = true;
    try {
        for (;;) {
        	// 获取前节点
            final Node p = node.predecessor();
            if (p == head) {
                int r = tryAcquireShared(arg);
                if (r >= 0) {
            		// 如果前节点是头结点，尝试的获取锁，获取成功，需要将当前节点设为第一个节点。
                    setHeadAndPropagate(node, r); // 如果存在无效节点（addWaiter中第一次的Node()）删除
                    p.next = null; // help GC
                    failed = false;
                    return;
                }
            }
            //检查是否需要挂起当前节点
            if (shouldParkAfterFailedAcquire(p, node) &&
                parkAndCheckInterrupt())
                throw new InterruptedException();
        }
    } finally {
        if (failed)
            cancelAcquire(node);
    }
}

1. 首先使用了CAS更换了头节点，然后检查下一个节点，如果同为shared类型，再做一个“releaseShared”操作

private void doReleaseShared() {
    /*
     * Ensure that a release propagates, even if there are other
     * in-progress acquires/releases.  This proceeds in the usual
     * way of trying to unparkSuccessor of head if it needs
     * signal. But if it does not, status is set to PROPAGATE to
     * ensure that upon release, propagation continues.
     * Additionally, we must loop in case a new node is added
     * while we are doing this. Also, unlike other uses of
     * unparkSuccessor, we need to know if CAS to reset status
     * fails, if so rechecking.
     */
    for (;;) {
        Node h = head;
        if (h != null && h != tail) {
            int ws = h.waitStatus;
            if (ws == Node.SIGNAL) {
                if (!compareAndSetWaitStatus(h, Node.SIGNAL, 0))
                //如果当前节点是SIGNAL意味着，它正在等待一个信号，  
				//或者说，它在等待被唤醒，因此做两件事，1是重置waitStatus标志位，2是重置成功后,唤醒下一个节点。
                    continue;            // loop to recheck cases
                unparkSuccessor(h);
            }
            else if (ws == 0 &&
                     !compareAndSetWaitStatus(h, 0, Node.PROPAGATE))
            //如果本身头节点的waitStatus是出于重置状态（waitStatus==0）的，将其设置为“传播”状态。
			//意味着需要将状态向后一个节点传播。
                continue;                // loop on failed CAS
        }
        if (h == head)                   // loop if head changed
            break;
    }
}
```

2.其实对于doAcquireShared方法，AQS还提供了集中类似的实现：

```
doAcquireShared(int):void 带参数请求共享锁。 （忽略中断）
doAcquireSharedInterruptibly(int):void 带参数请求共享锁，且响应中断。（每次循环时，会检查当前线程的中断状态，以实现对线程中断的响应）
doAcquireSharedNanos(int,long):void 带参数请求共享锁但是限制等待时间。（第二个参数设置超时时间，超出时间后，方法返回。）
```