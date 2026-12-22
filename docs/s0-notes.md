# S0 experiments

Setup: Spring Boot 4.1.2, Java 21.0.2, Tomcat 11.0.27. Bean count printed from `main` via
`ctx.getBeanDefinitionCount()`.

## Removing @SpringBootApplication

- **Change:** Commented out `@SpringBootApplication` on `PayflowApplication`.
- **Prediction:** Compiles, but fails at startup.
- **Result:** Correct. `APPLICATION FAILED TO START`:
  `Web application could not be started as there was no ServletWebServerFactory bean defined in the context.`
  The `Bean count` line in `main` was never reached.
- **Why:** `@SpringBootApplication` = `@SpringBootConfiguration` + `@ComponentScan` + `@EnableAutoConfiguration`.
  Tomcat is on the classpath, so Spring picks the SERVLET application type and needs a
  `ServletWebServerFactory` bean. That bean comes from auto-configuration, which is now off.
  The failure happens during context refresh, so `run()` never returns.
- **Note:** `PayflowApplication` is still a bean without the annotation: it is passed to
  `SpringApplication.run(...)` as the primary source, so no scanning is needed.
- **Boot 3:** same behavior; the class lives in `org.springframework.boot.web.servlet.server`
  (Boot 4: `org.springframework.boot.web.server.servlet`).
- **Open:** without the annotation and with `spring.main.web-application-type=none`, how many
  beans remain? Not measured yet.

### Extra: removing @RestController from PingController

- **Change:** Commented out `@RestController` on `PingController` (annotation on the application kept).
- **Result:** App starts, bean count 148 (one less). `ctx.getBean(PingController.class)` throws
  `NoSuchBeanDefinitionException`. The process stays alive (Gradle shows `EXECUTING`).
- **Why:** Component scan only registers annotated classes; the class compiles and is on the
  classpath, but it is not a bean. `main` dies with the exception, but Tomcat's non-daemon
  threads keep the JVM running.

## Changing the port

- **Skipped.** Idea for later: set `server.port=9090`, check `curl localhost:8080/ping`, and start
  a second instance on the same port to see the conflict.

## Counting beans

- **Prediction:** Without the annotation, only my own two beans (`PingController`,
  `PayflowApplication`) would disappear.
- **Result:**

  | Setup | Bean definitions |
  |---|---|
  | Default | 149 |
  | `@RestController` removed | 148 |
  | `@RestController` removed + `web-application-type=none` | 77 |

- **Why:** Most beans are not mine; about 147 come from auto-configuration (Tomcat, `DispatcherServlet`,
  Jackson, message converters, ...). Auto-configuration is conditional (`@ConditionalOnClass`,
  `@ConditionalOnMissingBean`, web application type), so turning off the web type dropped 71
  web-related bean definitions. My prediction was backwards: the annotation's auto-configuration
  provides most of the beans, and `PayflowApplication` stays registered anyway.
- **Note:** `getBeanDefinitionCount()` counts definitions (recipes), not created instances.
  `getBean` returned the same `PingController@3f1a4795` instance: default scope is singleton.

## Startup time

- **Result** (`Started PayflowApplication in ...`):

  | Setup | Startup |
  |---|---|
  | Default (servlet, Tomcat) | 0.63–0.64 s |
  | `web-application-type=none` | 0.40 s |

- **Why:** Without the web type, no embedded Tomcat is created and about 70 fewer beans are
  instantiated. Single runs on a laptop only; not a benchmark.
