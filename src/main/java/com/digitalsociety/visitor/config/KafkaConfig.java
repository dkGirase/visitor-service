package com.digitalsociety.visitor.config;

import com.digitalsociety.visitor.event.VisitorEvent;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ProducerFactory<String, VisitorEvent> producerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        config.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        config.put(ProducerConfig.RETRIES_CONFIG, 3);
        config.put(ProducerConfig.ACKS_CONFIG, "all");
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, VisitorEvent> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    // Topic declarations (auto-created if not exist)
    @Bean public NewTopic visitorCreatedTopic()        { return topic("VISITOR_CREATED"); }
    @Bean public NewTopic visitorApprovedTopic()       { return topic("VISITOR_APPROVED"); }
    @Bean public NewTopic visitorRejectedTopic()       { return topic("VISITOR_REJECTED"); }
    @Bean public NewTopic visitorCheckedInTopic()      { return topic("VISITOR_CHECKED_IN"); }
    @Bean public NewTopic visitorCheckedOutTopic()     { return topic("VISITOR_CHECKED_OUT"); }
    @Bean public NewTopic visitorTimeExtendedTopic()   { return topic("VISITOR_TIME_EXTENDED"); }
    @Bean public NewTopic visitorAutoCheckedOutTopic() { return topic("VISITOR_AUTO_CHECKED_OUT"); }

    private NewTopic topic(String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }
}