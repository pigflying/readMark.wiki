# Java内存泄漏的原因以及如何避免

## Java内存分配策略

- Java运行时的内存分配策略有三种：静态分配，展示分配，堆式分配

> 静态存储区（方法区）

- 主要存放静态方法、全局static数据和常量 这块内存在程序初始化时就已经分配好，并且在程序整个运行期间都存在

> 栈区

- 方法体内的局部变量都在栈上创建，方法结束时所持有的内存将会被释放

> 堆区

- 又称动态内存分配，存放对象实例和数组 java垃圾回收器负责回收。
- 如果方法的成员变量是一个对象，变量放到栈中，变量指向的对象所有信息在堆上

## Java内存管理

- 使用有向图进项对象的管理，对象不可达就可触发GC

## Java内存泄漏

> 内存泄漏的原因

- 对象存在内存，并且可达，但是不可用
- 典型例子

```
Vector v = new Vector(10);   
for (int i = 1; i < 100; i++) {   
    Object o = new Object();   
    v.add(o);   
    o = null;      
}
```

> 内存泄漏的发生场景

- 静态集合引起的内存泄漏, HashMap Vector比较常见的

```
Vector v = new Vector(10);   
for (int i = 1; i < 100; i++) {   
    Object o = new Object();   
    v.add(o);   
    o = null;      
}
```

- 当集合里面的对象被修改之后，再调用remove方法时不起作用

```
public static void main(String[] args)   {   
Set<Person> set = new HashSet<Person>();   
Person p1 = new Person("唐僧","pwd1",25);   
Person p2 = new Person("孙悟空","pwd2",26);   
Person p3 = new Person("猪八戒","pwd3",27);   
set.add(p1);   
set.add(p2);   
set.add(p3);   
System.out.println("总共有:"+set.size()+" 个元素!"); //结果：总共有:3 个元素!   
p3.setAge(2); //修改p3的年龄,此时p3元素对应的hashcode值发生改变   
set.remove(p3); //此时remove不掉，造成内存泄漏   
set.add(p3); //重新添加，居然添加成功   
System.out.println("总共有:"+set.size()+" 个元素!"); //结果：总共有:4 个元素!   
for (Person person : set)   
{   
System.out.println(person);   
}   
}
```
