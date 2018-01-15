# Java Collections

## 继承关系

- 接口用I标记，抽象类用AC标记，类用C表示，线程安全用（ts-thread-safe）

> 接口

```
Iterable(I)

Serializable(I)

Cloneable(I)

Collection(I)
	Iterable(I)

List(I) -- 保持添加顺序
	Collection(I)

Deque(I)
	Queue(I)

Queue(I)
	Collection(I)

BlockingQueue(I)
	Queue(I)

TransferQueue(I)
	BlockingQueue(I)

Set(I) -- only unique elements、unordered
	Collection(I)

SortedSet(I)
	Set(I)

NavigableSet(I)
	SortedSet(I)

Map(I)

ConcurrentMap(I)
	Map(I)

SortedMap(I)
	Map(I)

NavigableMap(I)
	SortedMap(I)

ConcurrentNavigableMap(I)
	ConcurrentMap(I)
	NavigableMap(I)

```

> 抽象类

```
AbstractCollection（AC）
	Collection(I)

AbstractList(AC)
	AbstractCollection（AC） 
	List(I)

AbstractSequentialList（AC）
	AbstractList(AC)

AbstractQueue(AC)
	AbstractCollection（AC）
	Queue(I)

AbstractSet(AC)
	AbstractCollection（AC）
	Set(I)

EnumSet(AC)
	Serializable(I)
	Cloneable(I)
	AbstractSet(AC)

ArrayDeque(AC)
	AbstractCollection（AC） 
	Serializable(I)
	Cloneable(I)
	Deque(I)

AbstractMap(AC)
	Map(I)

Dictionary(AC)
```

> 类

```
ConcurrentLinkedDeque(C)
	AbstractCollection（AC）
	Deque(I)
	Serializable(I)

ArrayList(C)
	List(I)
	Cloneable(I)
	Serializable(I)
	RandomAccess(I)

Vector(C)(TF)
	AbstractList(AC)
	List(I)
	Cloneable(I)
	Serializable(I)
	RandomAccess(I)

ArrayBlockingQueue（C） 【FIFO Object[] items  RentrantLock】
	AbstractQueue(AC)
	Serializable(I)
	BlockingQueue(I)

ConcurrentLinkedQueue(C)
	AbstractQueue(AC)
	Queue(I)
	Serializable(I)

DelayQueue(C)
	AbstractQueue(AC)
	BlockingQueue(I)

LinkedBlockingDeque(C)
	AbstractQueue(AC)
	Serializable(I)
	BlockingQueue(I)

LinkedBlockingQueue(C)
	AbstractQueue(AC)
	Serializable(I)
	BlockingQueue(I)

LinkedTransferQueue(C)
	Serializable(I)
	TransferQueue(I)

PriorityBlockingQueue(C)
	BlockingQueue(I)
	Serializable(I)

PriorityQueue(C)
	AbstractQueue(AC)
	Serializable(I)

SynchronousQueue(C) 【每一个插入操作，必须有一个响应的移除操作，实际不存储一个数据】
	AbstractQueue(AC)
	BlockingQueue(I)
	Serializable(I)

CopyOnWriteArraySet(C）
	AbstractSet(AC)
	Serializable(I)

HashSet(C)
	AbstractSet(AC)
	Serializable(I)
	Cloneable(I)
	Set(I)

TreeSet(C)
	AbstractSet(AC)
	Serializable(I)
	Cloneable(I)
	NavigableSet(I)

HashMap(C)
	AbstractMap(AC)
	Serializable(I)
	Cloneable(I)
	Map(I)

Hashtable(C)(TF)
	Serializable(I)
	Cloneable(I)
	Map(I)
	Dictionary(AC)

IdentityHashMap(C)
	AbstractMap(AC)
	Serializable(I)
	Cloneable(I)
	Map(I)

LinkedHashMap(C)
	Map(I)
	HashMap(C)

ConcurrentSkipListSet(C)
	AbstractSet(AC)
	Serializable(I)
	Cloneable(I)
	NavigableSet(I)

LinkedList(C)
	AbstractSequentialList（AC）
	Serializable(I)
	Cloneable(I)
	List(I)
	Deque(I)

JumboEnumSet(C)
	EnumSet(AC)

RegularEnumSet(C)
	EnumSet(AC)

ConcurrentHashMap(C) 【存储使用数组，节点会分为普通节点Map.Entry, TreeNode（红黑树节点），】
	AbstractMap(AC)
	Serializable(I)
	ConcurrentMap(I)

ConcurrentSkipListMap(C)
	AbstractMap(AC)
	Serializable(I)
	Cloneable(I)
	ConcurrentNavigableMap(I)

EnumMap(C)
	AbstractMap(AC)
	Serializable(I)
	Cloneable(I)

Properties(C)(TF)
	Hashtable(C)

Stack(C)(TF)
	Vector(C)
```

## 集合相关的问题(http://javahungry.blogspot.com/2015/05/50-java-collections-interview-questions-and-answers.html)

> Which methods you need to override to use any object as key in HashMap ?

- To use any object as key in HashMap , it needs to implement equals() and hashCode() method .

> What is the difference between ArrayList and Vector ?

- Vector is  synchronized while ArrayList is not synchronized
- Vector is slow as it is thread safe . In comparison ArrayList is fast as it is non synchronized
- A Vector defaults to doubling size of its array . While when you insert an element into the ArrayList ,      it increases
its Array size by 50% , but, Vector increases the capacity twice of its initial size.By default ArrayList size is 10 . It checks whether it reaches the       last  element then it will create the new array ,copy the new data of last array to new array ,then old array     is garbage collected by the Java Virtual Machine (JVM) . 
- ArrayList does not define the increment size . Vector defines the increment size。
- Vector is the only other class which uses both Enumeration and Iterator.While ArrayList can only use Iterator for traversing an ArrayList .
- ArrayList从版本1.2开始有的，vector从jdk开始就有了

> What is the difference between HashMap and Hashtable

- HashMap线程不安全，HashTable线程安全
- HashMap允许一个null的key 多个null的值，HashTable则不允许有null的key或者值
- HashMap可以使用iterator遍历, HashTable不可以
- Hashmap is much faster and uses less memory than Hashtable as former is unsynchronized
- Hashtable is a subclass of Dictionary class which is now obsolete in Jdk 1.7,so ,it is not used anymore. It is better off externally synchronizing a HashMap or using a ConcurrentMap implementation

> Arrange the following in the ascending order (performance):

- Hashtable  <  Collections.SynchronizedMap  <  ConcurrentHashMap  <  HashMap

> Difference between ArrayList and LinkedList in Java 

- ArrayList is the resizable array implementation of list interface , while LinkedList is the Doubly-linked list implementation of the list interface.
- Performance of ArrayList and LinkedList depends on the type of operation

```
op ArrayList LinkedList
get O(1) O(n)
insert or add O(1~n) O(1)
remove O(n) O(1~n)
```

- Reverse  Iterator :LinkedList has descendingIterator(),ArrayList we need to write our own code
- Initial Capacity : ArrayList creates an empty list of initial capacity 10, while LinkedList  only constructs the empty list without any initial capacity.
- Memory Overhead :  Memory overhead in LinkedList is more as compared to ArrayList as node in LinkedList needs to maintain the addresses of next and previous node. While in ArrayList  each index only holds the actual object(data).

> Differences between the Comparator（java.util） and the Comparable(java.lang) interfaces :

- Sort sequence :  In comparable ,Only one sort sequence can be created while in comparator many sort sequences can be   created .
- Comparable in Java is used to implement natural ordering of object. 例如： String, Date等
- Modify Classes :comparable需要修改比较类，重载compareTo方法，而comparator与排序类分开。

> Why Map interface does not extend the Collection interface in Java Collections Framework ?

- One liner answer : Map interface is not compatible with the Collection interface.
Explanation : Since Map requires key as well as value , for example , if we want to add key-value pair then we will use put(Object key , Object value) . So there are two parameters required to add element to the HashMap object  . In Collection interface add(Object o) has only one parameter. 
The other reasons are Map supports valueSet , keySet as well as other appropriate methods which have just different views from the Collection interface.

> What is CopyOnWriteArrayList ?  How it is different from  ArrayList in Java?

- 具体使用ReentrantLock加上Object[]实现的
- CopyOnWriteArrayList is a thread safe variant of ArrayList   in which all mutative operations like add , set are implemented by creating a fresh copy of the underlying array

> What is BlockingQueue in Java Collections Framework? 

- BlockingQueue implements the java.util.Queue interface . BlockingQueue supports  operations that wait for the queue to become non-empty when retrieving an element , and wait  for space to become available in the queue when storing an element .
It does not accept null elements.
Blocking queues are primarily designed for the producer-consumer problems.
BlockingQueue implementations are thread-safe and can also be used in inter-thread communications.
This concurrent Collection class was added in jdk 1.5

> Explain the importance of hashCode() and equals() method ? Explain the contract also ?

- HashMap object uses Key object hashCode() method and equals() method to find out the index to put the key-value pair. If we want to get value from the HashMap same both methods are used . Somehow, if both methods are not implemented correctly , it will result in two keys producing the same hashCode() and equals() output. The problem will arise that HashMap will treat both output same instead of different and overwrite the most recent key-value pair with the previous key-value pair.
Similarly all the collection classes that does not allow the duplicate values use hashCode() and equals() method to find the duplicate elements.So it is very important to implement them correctly.

```
a.  If  object1.equals(object2) , then  object1.hashCode() == object2.hashCode() should always be true.
b. If object1.hashCode() == object2.hashCode() is true does not guarantee object1.equals(object2)
```