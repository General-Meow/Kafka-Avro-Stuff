package serdes;

import com.google.gson.Gson;
import dto.Person;
import java.nio.charset.StandardCharsets;
import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.Serializer;

public class CustomDeserializer implements Deserializer<Person> {

  private Gson gson = new Gson();

  @Override
  public Person deserialize(String topic, byte[] data) {
    if (data == null) {
      return null;
    }
    return gson.fromJson(new String(data, StandardCharsets.UTF_8), Person.class);
  }
}
