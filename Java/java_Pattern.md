# Java的设计模式

## 单例模式

- 保证一个类仅有一个实例，并提供一个访问它的全局访问点。

### 饿汉式

> 例子：

```
public class Singleton {
    //在类内部实例化一个实例
    private static Singleton instance = new Singleton();
    //私有的构造函数,外部无法访问
    private Singleton() {
    }
    //对外提供获取实例的静态方法
    public static Singleton getInstance() {
        return instance;
    }
}
```

- 存在两问题：

```
A. 类加载多次会生成多个单例
B. 因为是在类加载的时候对象就会实例化，会造成不必要的浪费
```
- 下面几种写法可以解决上面的问题

### 静态内部类

> 代码例子

```
public class StaticInnerClassSingleton {
    //在静态内部类中初始化实例对象
    private static class SingletonHolder {
        private static final StaticInnerClassSingleton INSTANCE = new StaticInnerClassSingleton();
    }
    //私有的构造方法
    private StaticInnerClassSingleton() {
    }
    //对外提供获取实例的静态方法
    public static final StaticInnerClassSingleton getInstance() {
        return SingletonHolder.INSTANCE;
    }
}
```

- 与饿汉式一样都是使用classloader的机制来保证初始化instance唯一性
- 也解决了开始就被加载的问题

### 懒汉式

```
public class Singleton {
    //定义实例
    private static Singleton instance;
    //私有构造方法
    private Singleton(){}
    //对外提供获取实例的静态方法
    public static Singleton getInstance() {
        //在对象被使用的时候才实例化
        if (instance == null) {
            instance = new Singleton();
        }
        return instance;
    }
}
```

- 解决了开始加载问题，但是引入了线程安全问题，可能被同时new出来两个对象
- 通过synchronized来解决：

```
public class SynchronizedSingleton {
    //定义实例
    private static SynchronizedSingleton instance;
    //私有构造方法
    private SynchronizedSingleton(){}
    //对外提供获取实例的静态方法,对该方法加锁
    public static synchronized SynchronizedSingleton getInstance() {
        //在对象被使用的时候才实例化
        if (instance == null) {
            instance = new SynchronizedSingleton();
        }
        return instance;
    }
}
```

- 表面是解决了，但是效率很低99%情况下，是不需要同步的
- 可以换成双重检验锁：

```
public class Singleton {

    private static Singleton singleton;

    private Singleton() {
    }

    public static Singleton getSingleton() {
        if (singleton == null) {
            synchronized (Singleton.class) {
                if (singleton == null) {
                    singleton = new Singleton();
                }
            }
        }
        return singleton;
    }
}
```

- 缩小了同步的范围，但是还存在一个隐患，就是线程A已经看到了线程B初始化的对象（内存可见性）
- 但是线程B还尚未完成对象的初始化，有可能造成程序崩溃
- 可以通过volatitle来处理：

```
public class VolatileSingleton {
    private static volatile VolatileSingleton singleton;

    private VolatileSingleton() {
    }

    public static VolatileSingleton getSingleton() {
        if (singleton == null) {
            synchronized (VolatileSingleton.class) {
                if (singleton == null) {
                    singleton = new VolatileSingleton();
                }
            }
        }
        return singleton;
    }
}
```

- 还有一个问题，序列化的问题，如果实现Serializable，可能会导致多个实例
- 原因是：序列化会通过反射调用无参数的构造方法创建一个新的对象（http://www.hollischuang.com/archives/1144）
- 可以利用java的枚举类型来实现单例，避免了多线程、序列化等问题。

```
public enum  Singleton {

    INSTANCE;
    Singleton() {
    }
}
```

- 要防止序列化，还可以在Singleton类中定义readResolve方法，来解决

### jdk中单例

> java.lang.Runtime(采用了饿汉式)

```
public class Runtime {
    private static Runtime currentRuntime = new Runtime();

    public static Runtime getRuntime() {
        return currentRuntime;
    }

    private Runtime() {}
}
```

## 工厂模式

### 简单工厂模式

- 称为输入创建型模式，又叫静态工厂方法
- 为了解决一个借口多实现类的问题

> 一个简单实现的模型

- 需要一个工厂类角色、一个抽象产品角色、一个具体产品角色

例如：一个加减乘除运算代码

```
// 工厂
public class OperationFactory {

    public static Operation createOperation(String operation) {
        Operation oper = null;
        switch (operation) {

            case "+":
                oper = new OperationAdd();
                break;

            case "-":
                oper = new OperationSub();
                break;

            case "*":
                oper = new OperationMul();
                break;

            case "/":
                oper = new OperationDiv();
                break;
            default:
                throw new UnsupportedOperationException("不支持该操作");
        }
        return oper;
    }
}

// 使用

Operation operationAdd = OperationFactory.createOperation("+");
operationAdd.setValue1(10);
operationAdd.setValue2(5);
System.out.println(operationAdd.getResule());
```

- 违反了开闭原则（对修改是封闭的，对扩展是开放的）

### 工厂方法模式

- 称为工厂模式、虚拟构造器、或多态工厂模式  也属于创建模式
- 定义一个创建对象的接口，但让实现这个接口的类来决定实例化那个类。工厂方法让类的实例化推迟到子类中进行。

> 使用工厂模式的情况

```
一个类不知道他所需要的对象的类：在工厂方法模式中，客户端不需要知道产品类的类名，只需要知道工厂即可，具体的产品对象由具体工厂类创建；客户端需要知道创建具体产品的工厂。

一个类通过其子类来指定创建那个对象：在工厂方法模式中，对于抽象工厂类只需要提供一个创建产品的接口，而由其子类来确定具体要创建的对象，利用面向对象的多态性和里式替换原则，在
程序运行时，子类对象将覆盖父类对象，从而使得系统更容易扩展。

将创建对象的任务委托给多个工厂子类中的某一个，客户端在使用时可以无须关心是哪一个工厂子类创建产品子类，需要时再动态指定，可将具体工厂类的类名存储在配置文件或数据库中。
```

> 实现方式

- 角色

```
Product：抽象产品（Operation）

ConcreteProduct：具体产品(OperationAdd)

Factory：抽象工厂(IFactory)

ConcreteFactory：具体工厂(AddFactory)
```

```
//工厂接口
public interface IFactory {
    Operation CreateOption();
}

//加法类工厂
public class AddFactory implements IFactory {

    public Operation CreateOption() {
        return new OperationAdd();
    }
}

//除法类工厂
public class DivFactory implements IFactory {

    public Operation CreateOption() {
        return new OperationDiv();
    }
}

//除法类工厂
public class MulFactory implements IFactory {

    public Operation CreateOption() {
        return new OperationMul();
    }
}

//减法类工厂
public class SubFactory implements IFactory {

    public Operation CreateOption() {
        return new OperationSub();
    }
}

public class Main {

    public static void main(String[] args) {
        IFactory factory = new AddFactory();
        Operation operationAdd =  factory.CreateOption();
        operationAdd.setValue1(10);
        operationAdd.setValue2(5);
        System.out.println(operationAdd.getResult());
    }
}
```

> 使用工厂方法模式情况

```
创建对象需要大量重复的代码。

创建对象需要访问某些信息，而这些信息不应该包含在复合类中。

创建对象的生命周期必须集中管理，以保证在整个程序中具有一致的行为。
```

### jdk中的工厂模式

- java.util.Collection 中定义了一个iterator()抽象方法。

> 简答说明

```
java.util.Collection继承java.util.Iterator
java.lang.Proxy#newProxyInstance()
java.lang.Object#toString()
java.lang.Class#newInstance()
java.lang.reflect.Array#newInstance()
java.lang.reflect.Constructor#newInstance()
java.lang.Boolean#valueOf(String)
java.lang.Class#forName()
java.util.Calendar#getInstance()
java.util.ResourceBundle#getBundle()
java.text.NumberFormat#getInstance()
java.nio.charset.Charset#forName()
java.net.URLStreamHandlerFactory#createURLStreamHandler(String) (Returns singleton object per protocol)
java.util.EnumSet#of()
javax.xml.bind.JAXBContext#createMarshaller() and other similar methods
```

## 抽象工厂模式

- 提供一个创建一系列相关或相互依赖对象的接口，而无须指定它们具体的类。抽象工厂模式又称为Kit模式，属于对象创建型模式。

### 说明

- 产品族：位于不同产品等级结构中，功能相关的产品组成的家族。

> 一下情况使用工厂模式

```
一个系统不应当依赖于产品类实例如何被创建、组合和表达的细节，这对于所有类型的工厂模式都是重要的。

系统中有多于一个的产品族，而每次只使用其中某一产品族。

属于同一个产品族的产品将在一起使用，这一约束必须在系统的设计中体现出来。

系统提供一个产品类的库，所有的产品以同样的接口出现，从而使客户端不依赖于具体实现。
```

> 抽象工厂中的角色

```
AbstractFactory(抽象工厂)：用于声明生成抽象产品的方法

ConcreteFactory(具体工厂)：实现了抽象工厂声明的生成抽象产品的方法，生成一组具体产品，这些产品构成了一个产品族，每一个产品都位于某个产品等级结构中；

AbstractProduct(抽象产品)：为每种产品声明接口，在抽象产品中定义了产品的抽象业务方法；

Product(具体产品)：定义具体工厂生产的具体产品对象，实现抽象产品接口中定义的业务方法。
```

> jdk中的引用

```
javax.xml.parsers.DocumentBuilderFactory#newInstance()
javax.xml.transform.TransformerFactory#newInstance()
javax.xml.xpath.XPathFactory#newInstance()
```

## 观察者模式

- 解除了观察者与目标之间的耦合关系。为了解决多对象之间的依赖关系。

> 说明

- 存在三个角色，观察者、被观察者、主题
- 观察者与被观察者一般是一对多的关系，观察者可以向被观察者注册，需要观察的主题
- 被观察者的某个主题被触发，会一个个通知订阅者
- 每一个主题会保存观察者对象的一个引用列表

### Observer机制的实现

> 具体分析


```
1)      Subject(主题)需要为注册和注销观察者分别提供一个接口(如register, unRegister接口)。

2)      Observer（观察者）需要提供一个可以从Subject接受通知的接口（如update接口）。

Subject在状态发生变化时，利用改接口通知相应的Observer。

3)      下面的两点也需要满足：

(1)   拉模型（In the pull model）--主题需要提供一个接口，可以使观察者查询主题获得需要的状态信息来更新自己的状态。

(2)   推模型（In the push model）--主题发送观察者可能关注的状态信息。
```

> JDK中的观察者模式

- 观察者的抽象接口 java.util.Observer（void update(Observable o, Object arg)）
- 如果想确认某个对象的变更，则实现次接口

- 被观察者的父类 java.util.Observable (addObserver， deleteObserver，notifyObservers)
- 有观察者的注册，取消注册，批量取消，通知

