# java动态，静态代理

## 代理模式

- 为其他对象提供一个代理以控制对某个对象的访问。代理类负责为委托类处理消息，过滤消息并转发消息，以及进行消息被委托执行后的后续处理。

## Proxy的静态方法

```

> java.lang.reflect.Proxy

// 方法 1: 该方法用于获取指定代理对象所关联的调用处理器
static InvocationHandler getInvocationHandler(Object proxy) 

// 方法 2：该方法用于获取关联于指定类装载器和一组接口的动态代理类的类对象
static Class getProxyClass(ClassLoader loader, Class[] interfaces) 

// 方法 3：该方法用于判断指定类对象是否是一个动态代理类
static boolean isProxyClass(Class cl) 

// 方法 4：该方法用于为指定类装载器、一组接口及调用处理器生成动态代理类实例
static Object newProxyInstance(ClassLoader loader, Class[] interfaces, 
    InvocationHandler h)
```

> java.lang.reflect.InvocationHandler

```
// 该方法负责集中处理动态代理类上的所有方法调用。第一个参数既是代理类实例，第二个参数是被调用的方法对象
// 第三个方法是调用参数。调用处理器根据这三个参数进行预处理或分派到委托类实例上发射执行
Object invoke(Object proxy, Method method, Object[] args)
```

> java.lang.ClassLoader

```
类加载器 Proxy静态方法生成动态代理对象类同样需要通过类加载器来进行装在才能使用。它与普通类的唯一区别就是其字节码是由 JVM 在运行时动态生成的而非预存在于任何一个 .class 文件中。
```