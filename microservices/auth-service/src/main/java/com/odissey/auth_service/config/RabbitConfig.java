package com.odissey.auth_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitConfig {

    // PRODUCER: DIRECT EXCHANGE VERSO COMMENT-SERVICE

    public final static String USER_EXCHANGE = "user_exchange";
    public final static String USER_QUEUE = "user_comment_queue";
    public final static String USER_ROUTING_KEY = "user_routing_key";;

    @Bean(name = "userExchange")
    public DirectExchange userExchange(){
        return new DirectExchange(USER_EXCHANGE);
    }

    @Bean(name = "userQueue")
    public Queue userQueue(){
        return new Queue(USER_QUEUE, true);
    }

    @Bean(name = "userBinding")
    public Binding userBinding(@Qualifier("userQueue") Queue queue, @Qualifier("userExchange") DirectExchange exchange){
        return BindingBuilder.bind(queue).to(exchange).with(USER_ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter(){
        return new Jackson2JsonMessageConverter();
    }


}
