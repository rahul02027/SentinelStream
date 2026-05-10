package com.rahul.projects.fraudengine.config;

import com.rahul.projects.model.FraudResult;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${app.kafka.topic.fraud-result}")
    private String fraudResultTopic;

    @Bean
    public ProducerFactory<String, FraudResult> fraudResultProducerFactory()
    {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JacksonJsonSerializer.class);

        props.put(JacksonJsonSerializer.TYPE_MAPPINGS, "fraudResult:com.rahul.projects.model.FraudResult");

        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String , FraudResult> fraudResultKafkaTemplate()
    {
        return new KafkaTemplate<>(fraudResultProducerFactory());
    }

    @Bean
    public NewTopic fraudResultTopic() {

        return TopicBuilder
                .name(fraudResultTopic)
                .replicas(1)
                .partitions(3)
                .build();

    }

}
