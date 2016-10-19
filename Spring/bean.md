# Spring Bean生命周期

## initialization和destroy

- Q:如果想在Bean的属性Set完，销毁Bean之前做些事情

> 方式一（不提倡）： 实现InitializingBean接口的afterPropertiesSet方法，DisposableBean的destroy方法

> 方式二（比较推荐）：可以通过bean配置指定init-method和destroy-method方法

```
<bean name="giraffeService" class="com.giraffe.spring.service.GiraffeService" init-method="initMethod" destroy-method="destroyMethod">
</bean>
```

> 使用@PostConstruct和@PreDestroy注解

## 实现*Aware接口 在Bean中使用Spring框架的一些对象

- 针对某个实现这些接口的Bean定制初始化的过程

```
空接口： Aware
继承者：
- ApplicationContextAware 获取ApplicationContext对象，可以用来获取所有的Bean definition的名字
- BeanFactoryAware：获取BeanFactory对象，可以用来检测Bean的作用域
- BeanNameAware:获得Bean在配置文件中定义的名字。
- ResourceLoaderAware:获得ResourceLoader对象，可以获得classpath中某个文件
- ServletContextAware:在一个MVC应用中可以获取ServletContext对象，可以读取context中的参数
- ServletConfigAware在一个MVC应用中可以获取ServletConfig对象，可以读取config中的参数
```

## BeanPostProcessor

- 针对容器中所有的Bean, 或者某些Bean定制初始化过程，只需要实现此接口

```
postProcessBeforeInitialization: Bean初始化之前
postProcessAfterInitialization： Bean初始化之后
```

- 所以Bean的生命周期

```
Bean容器找到配置文件中Spring Bean的定义。
Bean容器利用Java Reflection API创建一个Bean的实例。
如果涉及到一些属性值 利用set方法设置一些属性值。
如果Bean实现了BeanNameAware接口，调用setBeanName()方法，传入Bean的名字。
如果Bean实现了BeanClassLoaderAware接口，调用setBeanClassLoader()方法，传入ClassLoader对象的实例。
如果Bean实现了BeanFactoryAware接口，调用setBeanClassLoader()方法，传入ClassLoader对象的实例。
与上面的类似，如果实现了其他*Aware接口，就调用相应的方法。
如果有和加载这个Bean的Spring容器相关的BeanPostProcessor对象，执行postProcessBeforeInitialization()方法
如果Bean实现了InitializingBean接口，执行afterPropertiesSet()方法。
如果Bean在配置文件中的定义包含init-method属性，执行指定的方法。
如果有和加载这个Bean的Spring容器相关的BeanPostProcessor对象，执行postProcessAfterInitialization()方法
当要销毁Bean的时候，如果Bean实现了DisposableBean接口，执行destroy()方法。
当要销毁Bean的时候，如果Bean在配置文件中的定义包含destroy-method属性，执行指定的方法。
```