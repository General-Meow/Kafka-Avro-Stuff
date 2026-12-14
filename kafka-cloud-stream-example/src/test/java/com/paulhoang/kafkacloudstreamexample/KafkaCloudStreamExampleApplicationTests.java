package com.paulhoang.kafkacloudstreamexample;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.in;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.paulhoang.kafkacloudstreamexample.dto.ExampleDestinationDto;
import com.paulhoang.kafkacloudstreamexample.dto.ExampleSourceDto;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

@SpringBootTest
@EmbeddedKafka(partitions = 1,
		bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class KafkaCloudStreamExampleApplicationTests extends AbstractKafkaTest{

	public static final String INPUT_TOPIC = "input-topic";
	public static final String OUTPUT_TOPIC = "output-topic";
	private static final String GROUP_NAME = "embeddedKafkaApplicationTest";

	@Test
	void contextLoads() {
	}

	@Override
	protected String getInputTopic() {
		return KafkaCloudStreamExampleApplicationTests.INPUT_TOPIC;
	}

	@Override
	protected String getOutputTopic() {
		return KafkaCloudStreamExampleApplicationTests.OUTPUT_TOPIC;
	}

	@Override
	protected String getGroupName() {
		return KafkaCloudStreamExampleApplicationTests.GROUP_NAME;
	}

	@Test
	void testSendReceive()
			throws IOException {
		ExampleSourceDto inputData = new ExampleSourceDto("12346", "aName", true);

		final ExampleDestinationDto result = runTest(inputData, ExampleDestinationDto.class);

		assertThat(result.getName()).isEqualTo("aName");
	}


}
