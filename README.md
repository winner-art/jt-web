# jt-web
京淘项目前端页面

## 本地运行（Mock 模式）

后端微服务（manage / sso / cart / order / search）以及 Redis、RabbitMQ 在本机不可用，
项目内置了一套 Mock 实现，可以不依赖任何外部服务直接启动浏览页面。

- 环境：JDK 8+（已在 JDK 21 上验证）、Maven 3.6+
- 启动：`mvn jetty:run`
- 访问：http://localhost:8082/index.html
- 打包：`mvn clean package`（产物 target/jt-web.war）

Mock 相关说明：

- `com.jt.common.*`、`com.jt.manage.pojo.*` 是对 jt-common、jt-manage-pojo 的本地实现：
  - `HttpClientService` 不发起真实请求，按 URL 返回构造好的商品、广告位、搜索、登录数据；
  - `RedisService` 用 JVM 内存 Map 代替 Redis（重启即失效）；
  - `ExtendedPropertyPlaceholderConfigurer` 同时负责 `${}` 占位符和 `@PropertyConfig` 字段注入。
- `web.xml` 只加载 `applicationContext.xml`，未加载 `applicationContext-redis.xml`、
  `applicationContext-rabbitmq.xml`、`applicationContext-httpclient.xml`。
- 未登录购物车走 Cookie，添加、修改数量、删除均可正常使用；登录/注册接口由 Mock 返回成功。
- 已知限制：下单（`/order/submit`）仍会失败，因为 `UserLoginInterceptor` / `UserCartInterceptor`
  尚未在 `springmvc-config.xml` 中注册，`UserThreadLocal` 始终为 null。
