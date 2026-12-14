package serdes;

import dto.Person;
import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serializer;

public class CustomSerdes implements Serde<Person> {

  @Override
  public Serializer<Person> serializer() {
    return new CustomSerializer();
  }

  @Override
  public Deserializer<Person> deserializer() {
    return new CustomDeserializer();
  }
}
