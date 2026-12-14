import dto.Person;
import java.util.Arrays;
import java.util.Map;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Branched;
import org.apache.kafka.streams.kstream.BranchedKStream;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.KTable;
import org.apache.kafka.streams.kstream.KeyValueMapper;
import org.apache.kafka.streams.kstream.Named;
import org.apache.kafka.streams.kstream.Printed;
import org.apache.kafka.streams.kstream.ValueMapper;
import serdes.CustomSerdes;

public class BasicWordCountStreams {

  //NOTE: you need to create the inbound topic before running.
  public static void main(String[] args) {
    Properties properties = new Properties();
    //You can customise the Serdes per topic level when using StreamsBuilder.stream(..., here)
    properties.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
    properties.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, CustomSerdes.class);
    properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
    properties.put(StreamsConfig.APPLICATION_ID_CONFIG, "basic-word-count-app");
    properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

    StreamsBuilder streamsBuilder = new StreamsBuilder();

    final KStream<String, String> namesStream = streamsBuilder
        .stream("names-topic", Consumed.with(Serdes.String(), Serdes.String()));

    namesStream.print(Printed.toSysOut());
    final Map<String, KStream<String, String>> allBranches = namesStream
        .peek((key, value) -> System.out.println(value))
        .split()
        .branch((key, value) -> value.startsWith("P"), Branched.withConsumer(ks -> ks.to("Ps")))
        .branch((key, value) -> value.startsWith("A"), Branched.as("As"))
        .defaultBranch(Branched.as("others"));


    final Topology topology = streamsBuilder.build();
    KafkaStreams kafkaStreams = new KafkaStreams(topology, properties);
    kafkaStreams.start();
    Runtime.getRuntime().addShutdownHook(new Thread(kafkaStreams::close));
    System.out.println("App Started");
  }

  private void simpleTransformAndFilterStream() {
    Properties properties = new Properties();
    //You can customise the Serdes per topic level when using StreamsBuilder.stream(..., here)
    properties.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
    properties.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, CustomSerdes.class);
    properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
    properties.put(StreamsConfig.APPLICATION_ID_CONFIG, "basic-word-count-app");
    properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

    StreamsBuilder streamsBuilder = new StreamsBuilder();

    final KStream<String, String> namesStream = streamsBuilder
        .stream("names-topic", Consumed.with(Serdes.String(), Serdes.String()));

    namesStream.print(Printed.toSysOut());
    namesStream
        .peek((key, value) -> System.out.println(value))
        .mapValues((readOnlyKey, value) -> value.toUpperCase())
        .peek((key, value) -> System.out.println(value))
        .mapValues(Person::new)
        .peek((key, value) -> System.out.println(value))
        .filter((key, person) -> {
          final String name = person.getName();
          return name.startsWith("P") || name.startsWith("O");
        })
        .peek((key, value) -> System.out.println("Got value" + value))
        .to("people-topic");

    final Topology topology = streamsBuilder.build();
    KafkaStreams kafkaStreams = new KafkaStreams(topology, properties);
    kafkaStreams.start();
    Runtime.getRuntime().addShutdownHook(new Thread(kafkaStreams::close));
    System.out.println("App Started");

  }
  private void kTableExample() {
    //    //lower case message
//    //provide lambda function to map it. It's the ValueMapper class underneath
//    final KTable<String, Long> countOfWords = inputStream.mapValues(value -> value.toLowerCase())
//        // split all the words in the message body into sep messages
//        .flatMapValues(value -> Arrays.asList(value.split(" ")))
//        // add the key to each message with the same value as the body
//        .selectKey((key, value) -> value)
//        // group messages based on keys
//        .groupByKey()
//        // count
//        .count();
//
//    countOfWords.toStream(Named.as("output-topic"));
//

  }
}
