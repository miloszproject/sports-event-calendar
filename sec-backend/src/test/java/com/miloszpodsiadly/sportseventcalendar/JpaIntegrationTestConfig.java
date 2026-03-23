package com.miloszpodsiadly.sportseventcalendar;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(basePackages = {
    "com.miloszpodsiadly.sportseventcalendar.repository",
    "com.miloszpodsiadly.sportseventcalendar.service.resolver",
    "com.miloszpodsiadly.sportseventcalendar.service.resolver.impl"
})
public class JpaIntegrationTestConfig {
}
