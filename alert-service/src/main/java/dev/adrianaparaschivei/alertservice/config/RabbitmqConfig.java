package dev.adrianaparaschivei.alertservice.config;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class RabbitmqConfig {

  private final RabbitmqProperties rabbitmqProperties;

  @Bean
  public TopicExchange alertTriggeredExchange() {
    return new TopicExchange(
            rabbitmqProperties.getExchange().getAlertTriggered(),
            true,  // durable - can survive restart
            false  // auto-delete - not deleted when last consumer unsubscribes
    );
  }

  @Bean
  public Queue alertTriggeredQueue() {
    return QueueBuilder
            .durable(rabbitmqProperties.getQueue().getAlertTriggered())
            .build();
  }

  @Bean
  public Binding alertTriggeredBinding() {
    return BindingBuilder
            .bind(alertTriggeredQueue())
            .to(alertTriggeredExchange())
            .with(rabbitmqProperties.getRoutingKey().getAlertTriggered());
  }

  @Bean
  public MessageConverter messageConverter() {
    return new Jackson2JsonMessageConverter();
  }

  @Bean
  public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setMessageConverter(messageConverter());
    return template;
  }
}