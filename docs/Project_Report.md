# Java EE 设计大作业

## 摘要

本项目是一个基于Java EE和Springboot开发的应用。系统使用Spring Security用于进行用户管理，持久层使用Spring Data JPA，并依托容器化方案利用 PostgreSQL 数据库对用户的战绩数据进行了持久化存储。

本文档详细涵盖了该系统的架构分析、核心组件设计、关键代码展示以及部署说明。

## 1 需求分析
+ 实现tomcat示例中的猜数游戏。
+ 提供登录页面，实现登录功能, 用户名称和用户密码保存在数据库表中, 加密方式选择BCrypt增加盐值实现更好的安全性。
+ 当用户进行完一局游戏，将用户名，次数，时间信息作为游戏成绩记录到数据库表中
+ 提供查看猜数游戏成绩功能页面，页面中包含按钮或者超链接提供清空游戏记录表功能
+ 使用数据库连接池技术
  

## 2 技术栈选型
采用以下架构选型及生产工具：
1.  基础设施：JDK 17, Maven 构建工具。
2.  控制框架：Spring Boot。
3.  安全框架：Spring Security。
4.  持久层方案：Spring Data JPA + Hibernate
5.  数据库方案：PostgreSQL。
6.  视图解析层：Tomcat Embed Jasper 实现JSP。

## 3 数据库设计

系统采用了关系型数据库管理系统 PostgreSQL，核心业务产生的数据由 `data.sql` / `schema.sql` 规范定义管理。

### 3.1 表结构说明

本项目共包含三个主要数据表，分别为 `users`、`authorities` 和 `game_records`，具体说明如下：

1. **users 表**
    - 用于存储用户的基本信息。
    - 字段包括：
      - `username`：用户名，主键，唯一标识用户。
      - `password`：用户密码（加密存储）。
      - `enabled`：布尔值，表示用户是否启用。

2. **authorities 表**
    - 用于存储用户的权限信息。
    - 字段包括：
      - `username`：关联用户表的用户名。
      - `authority`：权限名称（如角色）。
    - 约束：
      - `username` 为外键，关联 `users` 表。
      - `username` 和 `authority` 的组合必须唯一。

3. **game_records 表**
    - 用于记录用户的游戏历史。
    - 字段包括：
      - `id`：主键，自增。
      - `username`：关联用户表的用户名。
      - `guess_count`：本局游戏猜测次数。
      - `play_time`：游戏进行时间（时间戳）。

#### 3.2 初始数据说明

    系统在初始化时会自动向 `users` 和 `authorities` 表插入默认测试账号数据，便于开发和测试。相关 SQL 片段如下：

    ```sql
    -- 默认用户（密码均为123456，BCrypt加密）
    INSERT INTO users (username, password, enabled) VALUES 
    ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', true),
    ('player1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', true),
    ('player2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', true)
    ON CONFLICT (username) DO NOTHING;

    -- 默认权限
    INSERT INTO authorities (username, authority) VALUES 
    ('admin', 'ROLE_USER'),
    ('player1', 'ROLE_USER'),
    ('player2', 'ROLE_USER')
    ON CONFLICT (username, authority) DO NOTHING;
    ```

    这样，开发者可直接使用 `player1`、`player2` 等账号进行登录和功能体验，无需手动插入测试数据。


## 4 Spring Boot 配置说明

本项目的核心配置集中在 `application.yaml` 和 `pom.xml` 两个文件，分别用于应用参数设定和依赖管理。下面分别给出关键配置片段，并对主要配置项进行简要说明。

### 4.1  `application.yaml`

```yaml
spring:
    application:
        name: numGuess
    mvc:
        view:
            prefix: /WEB-INF/
            suffix: .jsp
    datasource:
        url: jdbc:postgresql://localhost:5432/guessdb
        username: postgres
        password: 123456
        driver-class-name: org.postgresql.Driver
    jpa:
        defer-datasource-initialization: false
        hibernate:
            ddl-auto: validate
        show-sql: true
        database-platform: org.hibernate.dialect.PostgreSQLDialect

server:
    port: 8080
```

**配置说明：**
- `spring.datasource.*`：配置数据库连接信息，需根据实际环境调整用户名、密码和数据库名。
- `spring.jpa.*`：JPA 相关参数，`ddl-auto: validate` 表示只校验表结构不自动建表，`show-sql: true` 可在控制台输出 SQL 语句，便于调试。
- `spring.mvc.view.*`：指定 JSP 视图文件的前缀和后缀。
- `server.port`：指定服务启动端口。

### 4.2 `pom.xml` 主要依赖

```xml
<dependencies>
    <!-- Spring Boot Starter Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <!-- Spring Boot Starter Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <!-- Spring Boot Starter Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <!-- JSP 支持 -->
    <dependency>
        <groupId>org.apache.tomcat.embed</groupId>
        <artifactId>tomcat-embed-jasper</artifactId>
    </dependency>
    <!-- PostgreSQL 驱动 -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
    </dependency>
    <!-- 热部署与开发工具 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-devtools</artifactId>
        <scope>runtime</scope>
    </dependency>
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    <!-- 测试依赖 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <!-- Spring Boot Maven 插件 -->
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
        <!-- Maven 编译插件 -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <configuration>
                <source>17</source>
                <target>17</target>
                <encoding>UTF-8</encoding>
                <compilerArgs>
                    <arg>-parameters</arg>
                </compilerArgs>
            </configuration>
        </plugin>
    </plugins>
</build>
```

**依赖说明：**
- 包含 Spring Boot Web、JPA、Security、JSP 渲染、PostgreSQL 驱动等核心依赖，满足项目运行和开发需求。
- `spring-boot-devtools` 用于热部署，`lombok` 简化实体类代码，`spring-boot-starter-test` 用于单元测试。
- Maven 插件配置指定了 Java 17 版本和编译参数。

### 4.3 配置要点

- 所有数据库连接、JPA 行为、端口等均在 `application.yaml` 中集中管理，便于环境切换和维护。
- 依赖管理采用 Maven，确保项目可移植性和依赖一致性。
- 支持 JSP 视图渲染，适配传统 Java EE 开发习惯。

如需自定义数据库、端口或依赖，只需修改上述两个文件并重新构建项目即可。


## 5 用户认证模块

本项目采用 Spring Security 结合 JDBC 方式实现用户认证，所有用户数据均存储于数据库（users/authorities 表），密码采用 BCrypt 加密。以下为核心配置代码及注释说明：

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 配置安全过滤链，定义哪些路径可匿名访问，哪些需认证
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests((requests) -> requests
                .requestMatchers("/login", "/css/**", "/js/**").permitAll() // 登录页和静态资源放行
                .anyRequest().authenticated() // 其他请求需认证
            )
            .formLogin((form) -> form
                .defaultSuccessUrl("/", true) // 登录成功后跳转首页
                .permitAll()
            )
            .logout((logout) -> logout.permitAll()); // 允许所有用户注销

        return http.build();
    }

    // 使用 JDBC 方式从数据库加载用户信息
    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }

    // 密码加密方式为 BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

**认证流程说明：**
- 用户访问受保护资源时，若未登录会自动跳转至 `/login` 页面。
- 登录表单提交后，Spring Security 自动根据数据库中的 `users` 和 `authorities` 表进行身份校验和权限加载。
- 密码校验采用 BCrypt 算法，保证安全性。
- 登录成功后跳转首页，用户可正常进行游戏及相关操作。

**数据库表结构要求：**
- `users` 表需包含 `username`, `password`, `enabled` 字段。
- `authorities` 表需包含 `username`, `authority` 字段。

通过上述配置，系统实现了标准的基于数据库的用户认证与权限管理，满足多用户并发和安全隔离需求。


## 6 持久层与实体类设计

本项目使用 Spring Data JPA 实现与 PostgreSQL 数据库的 O/RM 映射。相关的实体类和存储库设计如下：

### 6.1 实体映射类 (GameRecord)
`GameRecord` 类直接映射到数据库的 `game_records` 表：

```java
package com.example.numGuess.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "game_records")
public class GameRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    
    @Column(name = "guess_count")
    private Integer guessCount;
    
    @Column(name = "play_time")
    private LocalDateTime playTime;
}
```

**实体映射说明：**
- 使用 `@Entity` 和 `@Table` 注解将类与数据库表 `game_records` 绑定。
- 主键 `id` 采用 `@GeneratedValue(strategy = GenerationType.IDENTITY)` 策略，由数据库自动处理自增序列。
- 利用 Lombok 的 `@Data` 注解自动生成 Getter 和 Setter，精简了实体类的代码。

### 6.2 数据库访问接口 (GameRecordRepository)
借助 Spring Data JPA 提供的 CRUD 功能，并根据查询需求补充了定制方法：

```java
package com.example.numGuess.repository;

import com.example.numGuess.entity.GameRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface GameRecordRepository extends JpaRepository<GameRecord, Long> {
    List<GameRecord> findByUsernameOrderByPlayTimeDesc(String username);

    @Transactional
    void deleteByUsername(String username);
}
```

**持久层接口说明：**
- 接口继承 `JpaRepository`，自带常见的数据查询和持久化方法。
- `findByUsernameOrderByPlayTimeDesc` 方法基于 Spring Data 的命名查询约定，用于查询指定用户名下的游戏记录，并按游戏时间（`PlayTime`）降序排列。
- `deleteByUsername` 方法搭配 `@Transactional` 注解，用于在事务范围内清空特定用户的所有历史战绩。


## 7 多用户会话控制与游戏核心逻辑

为了支持多用户并发进行游戏且不互相干扰，本项目将游戏状态对象 `NumberGuessBean` 存储在对应用户的 `Session` 范围中。

```java
package com.example.numGuess.bean;

import java.io.Serializable;
import java.util.Random;

public class NumberGuessBean implements Serializable {
    private int randomNumber;
    private String hint;
    private int numGuesses;
    private boolean success;
    private int guess;

    public NumberGuessBean() {
        reset(); // 实例化默认开启一局新游戏
    }

    public void reset() {
        this.randomNumber = new Random().nextInt(100) + 1; // 答案生成：1-100
        this.numGuesses = 0;
        this.success = false;
        this.hint = "";
    }

    public void setGuess(String guessStr) {
        try {
            this.guess = Integer.parseInt(guessStr.trim());
            this.numGuesses++;
            // 核心比对法则
            if (this.guess == this.randomNumber) {
                this.success = true;
                this.hint = "";
            } else if (this.guess > this.randomNumber) {
                this.hint = "lower"; // 用户猜大了
            } else {
                this.hint = "higher"; // 用户猜小了
            }
        } catch (NumberFormatException e) {
            this.hint = "a valid number between 1 and 100";
        }
    }
    // ...各属性对应的 Getter 和 Setter ...
}
```

**游戏逻辑设计说明：**
- Tomcat 容器为每个会话创建一个 `HttpSession` 对象。通过将游戏状态 Bean 放入 Session，为每个用户分配独立的数据实例，实现了会话级别的数据隔离。
- `reset()` 方法在每次重置开局或创建新实例时，使用 `Random` 随机生成一个 1 到 100 之间的目标数字。
- `setGuess()` 处理用户的每次猜测尝试。它包含输入格式校验、猜数次数统计以及根据猜测结果更新提示信息（"higher" 或 "lower"）。


## 8 业务控制层设计 (GameController)

控制器作为 MVC 模式中的 C 层，接管来自 JSP 页面的所有请求调度工作。它通过调用相关组件更新状态，并将模型分配给合适的视图以进行响应。

```java
package com.example.numGuess.controller;

import com.example.numGuess.bean.NumberGuessBean;
import com.example.numGuess.entity.GameRecord;
import com.example.numGuess.repository.GameRecordRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class GameController {

    @Autowired
    private GameRecordRepository gameRecordRepository;

    @GetMapping("/")
    public String index(@RequestParam(value = "guess", required = false) String guessParam,
                        HttpSession session, Principal principal, Model model) {
        
        // 获取当前登录用户的游戏 Bean 若无则对其初始化新的游戏
        NumberGuessBean numguess = (NumberGuessBean) session.getAttribute("numguess");
        if (numguess == null) {
            numguess = new NumberGuessBean();
            session.setAttribute("numguess", numguess);
            System.out.println("【调试】用户 " + principal.getName() + " 开启新游戏，答案：" + numguess.getRandomNumber());
        }

        // 接收传参并执行核心判断
        if (guessParam != null && !guessParam.trim().isEmpty() && !numguess.getSuccess()) {
            numguess.setGuess(guessParam);
            
            // 通关鉴定与战绩落池，一次通关只写入数据一次
            if (numguess.getSuccess()) {
                GameRecord record = new GameRecord();
                record.setUsername(principal.getName());
                record.setGuessCount(numguess.getNumGuesses());
                record.setPlayTime(LocalDateTime.now());
                gameRecordRepository.save(record);
            }
        }

        model.addAttribute("username", principal.getName());
        return "numguess"; 
    }

    @GetMapping("/history")
    public String history(Principal principal, Model model) {
        List<GameRecord> records = gameRecordRepository.findByUsernameOrderByPlayTimeDesc(principal.getName());
        model.addAttribute("records", records);
        model.addAttribute("username", principal.getName());
        return "history";
    }

    @GetMapping("/clear-history")
    public String clearHistory(Principal principal) {
        gameRecordRepository.deleteByUsername(principal.getName());
        return "redirect:/history";
    }

    @GetMapping("/restart")
    public String restart(HttpSession session) {
        NumberGuessBean numguess = (NumberGuessBean) session.getAttribute("numguess");
        if (numguess != null) {
            numguess.reset();
        }
        return "redirect:/"; 
    }
}
```

**控制层路由设计说明：**
- 控制器利用 Spring MVC 的 `@GetMapping` 注解将 HTTP 请求映射到对应方法。如 `@GetMapping("/")` 用于处理游戏的入口和每次猜数的请求。
- 通过注入 Spring Security 的 `Principal` 对象，控制器能在后端安全地获取当前登录的用户名。并使用此标识关联所有游戏成绩写入，防止由于客户端传递用户名导致的模拟篡改风险。
- 数据入库控制在用户刚好猜对的情况下执行 (`if (numguess.getSuccess())`)。在检测到胜利后，控制器实例化 `GameRecord` 对象保存历史成绩并通过 JPA 持久化到 PostgreSQL。
- 对于 `clear-history` 或 `restart` 等状态更新操作，控制器使用 `redirect:` 视图前缀产生重定向，引导客户端刷新页面从而展示最新数据。

## 9 页面前端显示视图 (JSP)

工程严格采用符合标准的架构目录管理，将视图 `.jsp` 文件存放于 `src/main/webapp/WEB-INF/` 目录下，禁止客户端直接通过 URL 访问未渲染的页面文件。
本项目主要由两部分页面构成：主互动游戏面板 (`numguess.jsp`) 与历史成绩统计追踪页 (`history.jsp`)。

### 9.1 游戏主页面视图 (`numguess.jsp`)

```html
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.example.numGuess.bean.NumberGuessBean" %>
<%
    NumberGuessBean numguess = (NumberGuessBean) session.getAttribute("numguess");
    String username = (String) request.getAttribute("username");
%>
<html>
<head><title>Number Guess</title></head>
<body bgcolor="white">

<div style="text-align: right;">
    Welcome, <%= username %>! | 
    <a href="/history">View History</a> | 
    <a href="/logout">Logout</a>
</div>

<font size="4">
<% if (numguess.getSuccess()) { %>
  Congratulations!  You got it.
  And after just <%= numguess.getNumGuesses() %> tries.<p>
  Care to <a href="/restart">try again</a>?

<% } else if (numguess.getNumGuesses() == 0) { %>
  Welcome to the Number Guess game.<p>
  I'm thinking of a number between 1 and 100.<p>
  <form method="get" action="/">
  What's your guess? <input type="text" name="guess">
  <input type="submit" value="Submit">
  </form>

<% } else { %>
  Good guess, but nope.  Try <b><%= numguess.getHint() %></b>.
  You have made <%= numguess.getNumGuesses() %> guesses.<p>
  I'm thinking of a number between 1 and 100.<p>
  <form method="get" action="/">
  What's your guess? <input type="text" name="guess">
  <input type="submit" value="Submit">
  </form>
<% } %>

</font>
</body>
</html>
```


### 9.2 战绩查询页面 (`history.jsp`)

```html
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.example.numGuess.entity.GameRecord" %>
<%
    List<GameRecord> records = (List<GameRecord>) request.getAttribute("records");
    String username = (String) request.getAttribute("username");
%>
<html>
<head>
    <title>Number Guess - History</title>
</head>
<body bgcolor="white">

<div style="text-align: right;">
    User: <%= username %> | 
    <a href="/">Back to Game</a> | 
    <a href="/logout">Logout</a>
</div>

<h2>Your Game History</h2>

<% if (records != null && !records.isEmpty()) { %>
    <table border="1" cellpadding="5" cellspacing="0">
        <tr>
            <th>Record ID</th>
            <th>Tries</th>
            <th>Date & Time</th>
        </tr>
        <% for (GameRecord record : records) { %>
        <tr>
            <td><%= record.getId() %></td>
            <td><%= record.getGuessCount() %></td>
            <td><%= record.getPlayTime().toString().replace("T", " ").substring(0, 19) %></td>
        </tr>
        <% } %>
    </table>
    <br>
    <form method="get" action="/clear-history" onsubmit="return confirm('Are you sure you want to clear your game history?');">
        <input type="submit" value="Clear All History">
    </form>
<% } else { %>
    <p>No games played yet. Win a game to see it here!</p>
<% } %>

</body>
</html>
```

**页面设计说明：**
- 获取来自 Controller 层通过 `Model` 对象传入的列表数据 `records`。若表内含数据查询结果，则循环输出并以简易和兼容的 HTML 表格形式呈现游玩历程以及格式化显示时间。
- 对于 `Clear All History` 这一销毁类操作按键，添加了基于原生 JavaScript 的事件拦截确认提示 `onsubmit="return confirm(...)"`，提示系统避免因误触而导致不可恢复的历史战绩清退现象发生。

## 10 部署说明

### 10.1 依赖与服务支持
应用与数据库分离部署，要求使用系统的 `docker-compose` 指令管理独立的 PostgreSQL 服务端容器，从而配置项目必须的开发连接组件与底层。
```bash
docker-compose up -d
```
启动完成并检查数据库容器可用状态以避免程序由于 Spring Data JPA 在加载检查连接时的超时错误。

### 10.2 项目运行与进入
运行 Spring Boot 应用主应用文件 `NumGuessApplication.java` 或使用 Maven 命令在宿主机启动服务监听。正常载入项目后可使用浏览器访问应用分配的默认端口： `http://localhost:8080/`
鉴由于集成 Spring Security，任何尚未通过凭证的访客将被跳转进入鉴权认证逻辑：
- 开发环境提供默认登录测试账号： Username: `player1` (密码: 123456)。

验证机制正常放行并通过登录校验，即实现针对多人的应用游戏机制。

---
**项目总结**
本项目不仅按照标准重构了原由纯 JSP 构成的 JavaEE 范例，使模型与架构向主流基于 Spring Boot 注解的方法进化。由于使用了标准的并发内存区域技术，解决了多用户由于变量共用的安全隐患及隔离问题，全面并清晰的呈现了包括拦截器、数据层，控制派发等多层管理的一体化架构。