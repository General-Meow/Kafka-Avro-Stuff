package com.paulhoang.kafkacloudstreamexample;

import static org.apache.kafka.clients.consumer.ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.utils.KafkaTestUtils;

public abstract class AbstractKafkaTest {
  protected abstract String getInputTopic();
  protected abstract String getOutputTopic();
  protected abstract String getGroupName();

  @Autowired EmbeddedKafkaBroker embeddedKafka;

  <INPUT, OUTPUT> OUTPUT runTest(INPUT inputObject, Class<OUTPUT> outputClass)
      throws IOException {
    Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
    senderProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class);
    senderProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class);
    DefaultKafkaProducerFactory<byte[], byte[]> pf = new DefaultKafkaProducerFactory<>(senderProps);
    KafkaTemplate<byte[], byte[]> template = new KafkaTemplate<>(pf, true);
    template.setDefaultTopic(getInputTopic());
    ObjectMapper om = new ObjectMapper();
    template.sendDefault(om.writeValueAsBytes(inputObject));

    Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(getGroupName(), "false", embeddedKafka);
    consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
    consumerProps.put(KEY_DESERIALIZER_CLASS_CONFIG, ByteArrayDeserializer.class);
    consumerProps.put(VALUE_DESERIALIZER_CLASS_CONFIG, ByteArrayDeserializer.class);

    DefaultKafkaConsumerFactory<byte[], byte[]> cf = new DefaultKafkaConsumerFactory<>(consumerProps);
    Consumer<byte[], byte[]> consumer = cf.createConsumer();
    consumer.assign(Collections.singleton(new TopicPartition(getOutputTopic(), 0)));
    ConsumerRecords<byte[], byte[]> records = consumer.poll(Duration.ofSeconds(10));
    consumer.commitSync();
    return om.readValue(records.iterator().next().value(), outputClass);
  }

}
