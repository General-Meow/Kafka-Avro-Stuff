/*
 * Copyright 2021 Smarsh Inc.
 */

package com.paulhoang;

import io.confluent.kafka.serializers.KafkaAvroSerializer;
import java.util.Properties;
import org.apache.kafka.clients.producer.Callback;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

public class KafkaAvroProducer {

  public static void main(String[] args) {
    //setup the standard kafka properties
    System.out.println("DERP");
    Properties properties = new Properties();
    properties.setProperty("bootstrap.servers", "localhost:9092");
    properties.setProperty("acks", "all");
    properties.setProperty("retries", "10");
    properties.setProperty("schema.registry.url", "http://localhost:8081");

    //ensure we use the right serder and have the avro value serialiser
    properties.setProperty("key.serializer", StringSerializer.class.getName());
    properties.setProperty("value.serializer", KafkaAvroSerializer.class.getName());
    Producer<String, User> producer = new KafkaProducer<>(properties);

    //Use the avro maven build plugin to generate the classes from the avro schemas
    User.Builder userBuilder = User.newBuilder();
    final User user = userBuilder
        .setFirstName("Paul")
        .setLastName("Hoang")
        .setUsername("paul.hoang")
        .setEmail("myemail")
        .setCreatedDate(1000L)
        .setLastLogInDate(10L)
        .setReceiveEmails(false)
        .build();

    //because we send the data using the built avro dto, it knows to use that schema
    ProducerRecord<String, User> producerRecord = new ProducerRecord<>("user-topic", "key-1", user);
    producer.send(producerRecord, new Callback() {
      @Override
      public void onCompletion(RecordMetadata recordMetadata, Exception e) {
        if(e == null) {
          System.out.println("Data sent");
          System.out.println(recordMetadata);
        } else {
          e.printStackTrace();
        }
      }
    });
    System.out.println("HELLO");
    producer.flush();
    producer.close();
  }

}
