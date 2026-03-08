package com.notification.notification_service.Controller;

import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.*;

@RestController
@RequestMapping("/monitoring")
public class MonitoringController {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @GetMapping("/dlq-size")
    public long getDLQSize() {

        Properties props = new Properties();

        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "dlq-monitor");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);

        TopicPartition partition = new TopicPartition("notification-dlt", 0);

        consumer.assign(List.of(partition));

        consumer.seekToEnd(List.of(partition));

        long latestOffset = consumer.position(partition);

        consumer.seekToBeginning(List.of(partition));

        long earliestOffset = consumer.position(partition);

        consumer.close();

        return latestOffset - earliestOffset;
    }
}