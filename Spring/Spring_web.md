## spring中的web设计

- 由spring-web、spring-webmvc、spring-websocket和spring-webmvc-portlet 4个模块组成。

## SpringMVC

> 处理流程的主要步骤

- DispatcherServlet 前端控制器
- HandlerMapping 请求到处理映射器
- HandlerAdaper 处理器适配器
- ViewResolver 视图解析器
- Controller 处理器或页面控制器
- Validator 验证器
- Command 命令对象
- Form Oject 表单对象

> 它的核心开发步骤是：

```
1、DispatcherServlet 在 web.xml 中的部署描述，从而拦截请求到 Spring MVC；
2、HandlerMapping 的配置，从而将请求映射到处理器；
3、HandlerAdapter 的配置，从而支持多种类型的处理器；
4、ViewResolver 的配置，从而将逻辑视图名解析为具体视图技术；
5、Controller 的配置，从而进行功能处理。
```

> 核心架构的具体步骤如下：

```
1、首先用户发送请求——DispatcherServlet，前端控制器收到请求后自己不进行处理，而是委托给其他的解析器进行处理，作为统一访问点，进行全局的流程控制；
2、DispatcherServlet——HandlerMapping，HandlerMapping 将会把请求映射为 HandlerExecutionChain 对象（包含一个 Handler 处理器（页面控制器）对象、多个 HandlerInterceptor 拦截器）对象，通过这种策略模式，很容易添加新的映射策略；
3、DispatcherServlet——HandlerAdapter，HandlerAdapter 将会把处理器包装为适配器，从而支持多种类型的处理器，即适配器设计模式的应用，从而很容易支持很多类型的处理器；
4、HandlerAdapter——处理器功能处理方法的调用，HandlerAdapter 将会根据适配的结果调整真正的处理器的功能处理方法，完成功能处理；并返回一个 ModelAndView 对象（包含 模型数据、逻辑视图名）；
5、ModelAndView 的逻辑视图名——ViewResoler，ViewResoler 将吧逻辑视图名解析为具体的 View，通过这种策略模式，很容易更换其他视图技术；
6、View——渲染，View 会根据传进来的 Model 模型数据进行渲染，此处的 Model 实际是一个 Map 数据结构，因此很容易支持其他视图技术；
7、返回控制权给 DispatcherServlet，由 DispatcherServlet 返回响应给用户，到此一个流程结束。
```

### DispatcherServlet设计(https://my.oschina.net/kaywu123/blog/648744)



## spring-web

- 为Spring提供了最基础Web支持，主要建立于核心容器之上，通过Servlet或者Listeners来初始化IoC容器，也包含一些与Web相关的支持。

## spring-webmvc

- 一个的Web-Servlet模块，实现了Spring MVC（model-view-controller）的Web应用。

## spring-websocket

- 主要是与Web前端的全双工通讯的协议。

## spring-webmvc-portlet

- 是知名的Web-Portlets模块（Portlets在Web门户上管理和显示的可插拔的用户界面组件。Portlet产生可以聚合到门户页面中的标记语言代码的片段，如HTML，XML等），主要是为SpringMVC提供Portlets组件支持。