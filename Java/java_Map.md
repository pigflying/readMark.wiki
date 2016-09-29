# HashMap

- java.util.concurrent.ConcurrentHashMap

# CurrentHashMap

- 文章：http://www.importnew.com/21781.html?hmsr=toutiao.io&utm_medium=toutiao.io&utm_source=toutiao.io
- 使用了多个锁代替了HashTable中的单个所，也就锁分离技术

## java存储模型(JMM) - happens-before

> 问题：

- 如何让多线程之间，对象的状态对于各线程的“可视性”是顺序一致的

> 解释：

- JMM为所有程序内部动作定义了一个偏序关系，叫做happens-before。要想保证执行动作B的线程看到动作A的结果（无论A和B是否发生在同一个线程中），A和B之间就必须满足happens-before关系。

> java编译器的重排序有可能导致代码的执行顺序与代码顺序不一致。重排序是JVM针对现代CPU的一种优化。

- java语言规范规定了JVM要维护线程类似书序语义：只要程序的最终结果等同于它在严格的顺序环境中执行的结果，所以上述行为是允许的。


```
简单的说：假设代码有两条语句，代码顺序是语句1先于语句2执行；那么只要语句2不依赖于语句1的结果，打乱它们的顺序对最终的结果没有影响的话，那么真正交给CPU去执行时，他们的顺序可以是没有限制的。可以允许语句2先于语句1被CPU执行，和代码中的顺序不一致。
```

> 从线程工作内存协会主存时顺序无法保证。

- JLS中对线程和主存互操作定义了6个行为，分别为load，save，read，write，assign和use，这些操作行为具有原子性

> happens-before规则：

```
① 程序次序法则：线程中的每个动作A都happens-before于该线程中的每一个动作B，其中，在程序中，所有的动作B都能出现在A之后。
② 监视器锁法则：对一个监视器锁的解锁 happens-before于每一个后续对同一监视器锁的加锁。 
③ volatile变量法则：对volatile域的写入操作happens-before于每一个后续对同一个域的读写操作。
④ 线程启动法则：在一个线程里，对Thread.start的调用会happens-before于每个启动线程的动作。
⑤ 线程终结法则：线程中的任何动作都happens-before于其他线程检测到这个线程已经终结、或者从Thread.join调用中成功返回，或Thread.isAlive返回false。
⑥ 中断法则：一个线程调用另一个线程的interrupt happens-before于被中断的线程发现中断。
⑦ 终结法则：一个对象的构造函数的结束happens-before于这个对象finalizer的开始。
⑧ 传递性：如果A happens-before于B，且B happens-before于C，则A happens-before于C
```

> Volatile：一种轻量级的锁

- 它对于多线程不是一种互斥的关系
- 用volatile修饰的变量，不能保证该变量状态的改变对于其他线程来说是一种“原子化操作”。
- volatile修改的变量，实际上是read-modify-write三项操作
- volatile只保证修改之后的值对于后续的读都是可见的

> 经过前面的了解，下面我们用Happens-Before规则理解一个经典问题：双重检测锁(DCL)为什么在java中不适用？

- 如果不能保证每一个操作是原子的，这个操作对于多线程是安全的

> get操作的分析

- 默认创建好的ConcurrentHashMap结构

```
ConcurrentHashMap 分为多个segments(默认16) 每一个segment分为多个entries(默认16)
```

- 每一个segments继承RentrantLock
- 分离锁与分拆锁

```
分拆锁(lock spliting)就是若原先的程序中多处逻辑都采用同一个锁，但各个逻辑之间又相互独立，就可以拆(Spliting)为使用多个锁，每个锁守护不同的逻辑。 分拆锁有时候可以被扩展，分成可大可小加锁块的集合，并且它们归属于相互独立的对象，这样的情况就是分离锁(lock striping)。（摘自《Java并发编程实践》）
```

```
transient volatile int count;

public V get(Object key) {
    int hash = hash(key); // throws NullPointerException if key null
    return segmentFor(hash).get(key, hash);
}

V get(Object key, int hash) {
        if (count != 0) { // read-volatile // ①
            HashEntry<K,V> e = getFirst(hash); 
            while (e != null) {
                if (e.hash == hash && key.equals(e.key)) {
                    V v = e.value;
                    if (v != null)  // ② 注意这里
                        return v;
                    return readValueUnderLock(e); // recheck
                }
                e = e.next;
            }
        }
        return null;
}
```



