package serdes;

import com.google.gson.Gson;
import dto.Person;
import java.nio.charset.StandardCharsets;
import org.apache.kafka.common.serialization.Serializer;

public class CustomSerializer implements Serializer<Person> {

  private Gson gson = new Gson();

  @Override
  public byte[] serialize(String topic, Person data) {
    return gson.toJson(data).getBytes(StandardCharsets.UTF_8);
  }
}
