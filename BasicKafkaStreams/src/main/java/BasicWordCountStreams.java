import java.util.Arrays;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.KTable;
import org.apache.kafka.streams.kstream.KeyValueMapper;
import org.apache.kafka.streams.kstream.Named;
import org.apache.kafka.streams.kstream.ValueMapper;

public class BasicWordCountStreams {

  public static void main(String[] args) {
    Properties properties = new Properties();
    properties.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
    properties.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass());
    properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:31090");
    properties.put(StreamsConfig.APPLICATION_ID_CONFIG, "basic-word-count-app");
    properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

    StreamsBuilder streamsBuilder = new StreamsBuilder();

    final KStream<String, String> inputStream = streamsBuilder.stream("input-topic");
    //lower case message
    //provide lambda function to map it. It's the ValueMapper class underneath
    final KTable<String, Long> countOfWords = inputStream.mapValues(value -> value.toLowerCase())
        // split all the words in the message body into sep messages
        .flatMapValues(value -> Arrays.asList(value.split(" ")))
        // add the key to each message with the same value as the body
        .selectKey((key, value) -> value)
        // group messages based on keys
        .groupByKey()
        // count
        .count();

    countOfWords.toStream(Named.as("output-topic"));

  }
}
