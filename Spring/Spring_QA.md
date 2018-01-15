## Name some of the design patterns used in Sprint Framework?

```
Proxy – used heavily in AOP, and remoting.
Singleton – beans defined in spring config files are singletons by default.
Template method – used extensively to deal with boilerplate repeated code e.g. RestTemplate, JmsTemplate, JpaTemplate.
Front Controller – Spring provides DispatcherServlet to ensure an incoming request gets dispatched to your controllers.
View Helper – Spring has a number of custom JSP tags, and velocity macros, to assist in separating code from presentation in views.
Dependency injection – Center to the whole BeanFactory / ApplicationContext concepts.
Factory pattern – BeanFactory for creating instance of an object.
```

## Template method pattern

-[官方地址](https://en.wikipedia.org/wiki/Template_method_pattern)

> 例如jdbcTemplate

- jdbcTemplate继承jdbcAccessor, accessor会处理DataSource、log、Exception问题

```
Base class for {@link org.springframework.jdbc.core.JdbcTemplate} and other JDBC-accessing DAO helpers, defining common properties such as
DataSource and exception translator.
```

- implements JdbcOperations - 定义了一些数据库的操作（query,execute,update等）

## How does Spring guarantees a single instance per container?

- spring bean默认是Singleton，保证在一个容器中只有一个类的实例，但是不是完全通过Singleton Design Pattern来实现的
- Once a singleton bean is created by the container, it is kept in a container specific singleton cache. The next time if a request is made with either the id, name or alias of the bean, it is returned from the cache.