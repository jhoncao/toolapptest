package com.tansun.config;

import com.tansun.common.Handler;
import com.tansun.service.chain.ConcreteHandlerA;
import com.tansun.service.chain.ConcreteHandlerB;
import com.tansun.service.chain.HandlerChain;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HandlerConfig {

    @Bean
    public Handler concreteHandlerA() {
        return new ConcreteHandlerA();
    }

    @Bean
    public Handler concreteHandlerB() {
        return new ConcreteHandlerB();
    }

    @Bean
    public HandlerChain handlerChain() {
        HandlerChain chain = new HandlerChain();
        chain.addHandler(concreteHandlerA());
        chain.addHandler(concreteHandlerB());
        return chain;
    }
}
