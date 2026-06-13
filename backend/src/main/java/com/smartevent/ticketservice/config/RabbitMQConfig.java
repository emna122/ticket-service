package com.smartevent.ticketservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;


@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.queues.reservation-confirmed}")
    private String reservationConfirmedQueue;

    @Value("${rabbitmq.queues.ticket-generated}")
    private String ticketGeneratedQueue;

    @Value("${rabbitmq.routing-keys.reservation-confirmed}")
    private String reservationConfirmedRoutingKey;

    @Value("${rabbitmq.routing-keys.ticket-generated}")
    private String ticketGeneratedRoutingKey;

    @Bean
    public TopicExchange eventExchange() {
        return new TopicExchange(exchange, true, false);
    }

    @Bean
    public Queue reservationConfirmedQueue() {
        return new Queue(reservationConfirmedQueue, true);
    }

    @Bean
    public Queue ticketGeneratedQueue() {
        return new Queue(ticketGeneratedQueue, true);
    }

    @Bean
    public Binding bindingReservationConfirmed() {
        return BindingBuilder
                .bind(reservationConfirmedQueue())
                .to(eventExchange())
                .with(reservationConfirmedRoutingKey);
    }

    @Bean
    public Binding bindingTicketGenerated() {
        return BindingBuilder
                .bind(ticketGeneratedQueue())
                .to(eventExchange())
                .with(ticketGeneratedRoutingKey);
    }

    @Bean
    public MessageConverter messageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonMessageConverter(mapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}