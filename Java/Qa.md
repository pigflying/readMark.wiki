#各种QA

> finally语句内的代码一定会被执行，对么？

```
try{
	if(choice)
		while(true);
	else
		System.exit(1);
}
```

- 无论choice为什么值，finally中的代码都不会被执行

> 如果有一个类C, 其中一个方法m中调用this.getClass是不是永远返回C?

- 不。C的子类方法中调用m方法，要么m不存在，要么子类某个方法调用super.m()  都会返回子类名，而不是C.m()中的C
- 不过如果C被final修饰le, 则每次返回的都是C是成立的。

> 调用get方法，Properties对象总是是忽略默认值？

- 例子：

```
Properties defaults = new Properties();
defaults.put("color", "black");
Properties props = new Properties(defaults);
System.out.println(props.get("color")+","+props.getProperty(color));
// This prints "null, black"
```
- get是继承子hashtable的方法会忽略默认值，并且返回object
- getProperty声明了返回值为String, 会查看默认值

```
public String getProperty(String key) {
    Object oval = super.get(key);
    String sval = (oval instanceof String) ? (String)oval : null;
    return ((sval == null) && (defaults != null)) ? defaults.getProperty(key) : sval;
}
```

> null是Object类型么？

- null instanceof oject 会返回false
- (String)null == (Hashtable)null 返回true. null只有一个

> Integer的缓存策略

- 例子：

```
Integer integer1 = 3;
Integer integer2 = 3;
if(integer1 == integer2) System.out.println("integer1 == integer2");
else System.out.println("integer1 != integer2");
Integer integer3 = 300;
Integer integer4 = 300;
if(integer3 == integer4) System.out.println("integer3 == integer4");
else System.out.println("integer3 != integer4");

//输出：
//integer1 == integer2
//integer3 != integer4
```

- Integer 整型对象在内部实现中通过使用相同的对象引用实现了缓存和重用，但只适用于 -128 ~ 127(因为这个区间是使用最广泛的)
- 只在自动装箱（valueOf）的时候有用，使用构造器是不能被缓存的
- valueOf的源码：

```
public static Integer valueOf(int i) {
    if (i >= IntegerCache.low && i <= IntegerCache.high)
        return IntegerCache.cache[i + (-IntegerCache.low)];
    return new Integer(i);
}
```
- 自动装箱的最大值127 可以通过JVM的启动参数修改 XX:AutoBoxCacheMax=size
- 缓存机制还适用于ByteCache、ShortCache、LongCache等

> volitile实现可见性

- 保证线程间共享变量，不保证原子性
- 写volitile变量的过程：

```
A. 改变工作内存中的volitile变量的副本
B. 将修改之后的副本刷新到主内存中去
```

- 读取volitile变量的过程

```
A. 从主内存中读取最新的volitile变量值到工作内存中
B. 从工作内存中读取volitile的副本
```

- 使用场景

```
不变量的写入不依赖于当前值 例：Boolean,温度等。
该变量没有包含在具有其他变量的不变式中 例如：存在两个volititle low 和 high ，表达式low < high就不满足
```

> volitile不保证原子性

- 例如：

```
private int number = 0; number ++;
读取number
number ++
写回number
```
- 多线程操作时，即使加上volitile还是不能够保证原子性的

> Java 枚举的线程安全性以及序列化问题

- 反编译一个枚举类型，java会帮我们生成一个类(public final class)继承enum
- 枚举变量都是public static final 类型，并且初始化都是放到了一个static块中
- 在类被第一次使用的时候加载和初始化，而java类的加载和初始化是线程安全的。





