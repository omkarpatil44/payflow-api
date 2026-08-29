package com.PayFlow.UPIstylePyment;

import org.h2.server.web.JakartaWebServlet;
import org.h2.tools.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;

/**
 * Main entry point for PayFlow.
 *
 * Placed at com.PayFlow.UPIstylePyment (the root package) so that
 * @SpringBootApplication's component scan covers ALL sub-packages:
 *   entity, repository, service, controller
 *
 * No need for scanBasePackages, @EntityScan, or @EnableJpaRepositories —
 * Spring Boot handles all of that automatically when the main class
 * sits at the root package.
 */
@SpringBootApplication
public class UpIstylePymentAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(UpIstylePymentAppApplication.class, args);
    }

    /**
     * Starts H2's TCP server on port 9092.
     * Exposes the in-memory database over TCP so the H2 console servlet
     * connects to the SAME instance that Hibernate created the tables in.
     */
    @Bean(initMethod = "start", destroyMethod = "stop")
    public Server h2TcpServer() throws Exception {
        return Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092");
    }

    /**
     * Registers H2's web console at /h2-console/*.
     *
     * Access : http://localhost:8081/h2-console
     * JDBC URL : jdbc:h2:mem:payflowdb
     * Username : sa  |  Password: (blank)
     */
    @Bean
    public ServletRegistrationBean<JakartaWebServlet> h2ConsoleServlet() {
        ServletRegistrationBean<JakartaWebServlet> bean =
                new ServletRegistrationBean<>(new JakartaWebServlet(), "/h2-console/*");
        bean.addInitParameter("webAllowOthers", "false");
        bean.addInitParameter("jdbc.url",
                "jdbc:h2:mem:payflowdb;DB_CLOSE_DELAY=-1;NON_KEYWORDS=USER");
        bean.addInitParameter("jdbc.user", "sa");
        bean.addInitParameter("jdbc.password", "");
        bean.setLoadOnStartup(1);
        return bean;
    }
}
