# Interview notes

One question per line of thought, answers short enough to say out loud. Details live in the step notes.

## S0 — Spring Boot startup

**What does `@SpringBootApplication` do?**
It combines `@SpringBootConfiguration`, `@ComponentScan` and `@EnableAutoConfiguration`. Component scan finds my beans; auto-configuration adds framework beans like Tomcat and Jackson based on the classpath. When I removed it, startup failed because no `ServletWebServerFactory` bean existed.

**Where do the beans in a Boot app come from?**
Three sources: the class passed to `SpringApplication.run`, component scanning, and conditional auto-configuration. In payflow, 147 of 149 bean definitions came from auto-configuration; switching the web type to `none` dropped the count to 77.

**What happens if a class has no stereotype annotation?**
It compiles but is not a bean, so `getBean` throws `NoSuchBeanDefinitionException` and nothing injects it. A missing `@Service` is a common cause of this error.

**Why does a Boot web app keep running after `main` returns?**
The JVM exits only when all non-daemon threads finish, and Tomcat's threads are non-daemon. Without a web server the same app exits as soon as `main` ends.
