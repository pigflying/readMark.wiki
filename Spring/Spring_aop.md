# 面向切面编程（Spring）

- 分为三个主要的模块spring-aop、spring-aspects、spring-instrumentation

## spring-aop

- 以JVM的动态代理技术为基础，然后设计出一系列的Aop横切实现，例如：前置通知、返回通知、异常通知等。
- Pointcut接口匹配切入点，可以使用现有的切入点来设计横切面，也可以扩展相关方法根据需求进行切入。

## spring-aspects

- 主要为spring Aop提供多种Aop实现方法

## spring-instrumentation

- 基于java中的“java.lang.instrument”进行设计的

```
java.lang.instrument

指的是可以用独立于应用程序之外的代理（agent）程序来监测和协助运行在JVM上的应用程序.
应该算是Aop的一个支援模块，主要作用是在JVM启用时，生成一个代理类，程序员通过代理类在运行时修改类的字节，从而改变一个类的功能，实现Aop的功能
```