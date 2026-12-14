## Learning Kafka

#### Commands
- `kafka-topics --create --topic my-topic --partitions 3 --replication-factor 1 --zookeeper 127.0.0.1:2181`    : to create a kafka topic of `my-topic` with 3 partitions and 1 replication
- `connect-standalone <worker.properties> <connector.properties>`    : Run a connector in single process mode
- `curl -s 127.0.0.1:8083/connectors | jq`                           : return a list of installed connectors
- `curl -s -X POST -H "Content-Type: application/json" --data '{"name": "file-stream-demo-distributed", "config":{"connector.class":"org.apache.kafka.connect.file.FileStreamSourceConnector","key.converter.schemas.enable":"true","file":"demo-file.txt","tasks.max":"1","value.converter.schemas.enable":"true","name":"file-stream-demo-distributed","topic":"demo-2-distributed","value.converter":"org.apache.kafka.connect.json.JsonConverter","key.converter":"org.apache.kafka.connect.json.JsonConverter"}}' http://127.0.0.1:8083/connectors | jq`         : create a new connector


### Kafka Avro

#### Types

- There are a number of simple types that avro supports, they are effectively the same as java:
    - null
    - boolean
    - int (32 signed bit)
    - long (64 signed bit)
    - float
    - double
    - byte
    - String
- An example of a schema file using a type:

```json
{
  'type': 'string'
}
```

- Avro also supports `complex types`, these are:
    - Enums //field
      example: `{ 'type': 'enum', 'name': 'customer_status', 'symbols': ['GOLD', 'SILVER', 'BRONZE']}`
    - Arrays // `{ 'type': 'array', 'name': 'customerEmails', 'items': 'string'}`
    - Maps // `{ 'type': 'map', 'name': 'secretQuestions', 'values': 'string'}`
    - Unions // allows multiple types in a field e.g. strings, ints, booleans, use an array of types. This is the type to use for fields that are optional, just use the `default` property set to `null`.
    - References to other schema's as a type

- Enums, once set, you cant change the values in the symbols array if you want to maintain
  compatability
- Arrays, you need to provide the `items` property to define the type of elements in the array
- Map, key value pair where the key is a string, you need to provide the `values` property to define
  the type of values in the map
- Unions, if a default is provided, it must be the same type as the first element of types in that
  field e.g. `{'type': ['string', 'int'], 'default': 'five '}`
  - if you want to have an optional field do `{'type': ['null', 'int'], 'default': 'null'}`

- In addition to the types above, avro supports `logical types`, these are:
    - `decimals` (bytes)
    - `date` (int) days since epoch Jan 1st 1970
    - `time-millis` (long) millis since the start of the day
    - `timestamp-millis` (long) millis since epoch
- To use one of these logical types, just add the property `logicalType` in the `Field`
  e.g. `{"name":"birthday", "type": "long", "logicalType": "timestamp-millis"} `
- The decimal type is very important. You should always use it if you want to store or calculate
  exact numbers, e.g. calculating cart money. As somethings you get floating point arthimatic errors
  with floats/doubles e.g. 1.999999999991
    - Also to note, as `decimals` are stored as bytes, you cannot print the value out from the json,
      as it would be giberish
    - It's still new, so not all libraries support it for now.
    - You can use a String for now and convert that to your needed value if required

### Schemas

- In Avro, the schemas are called `Avro Record Schema`
- These are defined in json
- Some of the common fields in the record schema are:

```json
{
  'name': 'xxx',
  // name of the schema
  'namespace': '',
  // like the java package
  'doc': 'xxx',
  // any documentation
  'aliases': 'xxx',
  // any other name for this schema
  'fields': [
    // an array of json object describing fields
    {
      'name',
      // name of the field
      'doc',
      // documentation for the field
      'type',
      // the type of the field
      'default'
      // optional default value for the field
    }
  ]
}
```

- Heres an example of a record schema

```json
{
  'name': 'Customer',
  'namespace': 'com.paulhoang.customer',
  'doc': 'The customer schema',
  'fields': [
    {
      'name': 'first_name',
      'type': 'string',
      'doc': 'the first name of the customer'
    },
    {
      'name': 'last_name',
      'type': 'string',
      'doc': 'the last name of the customer'
    },
    {
      'name': 'age',
      'type': 'int',
      'doc': 'the age of the customer'
    },
    {
      'name': 'height',
      'type': 'float',
      'doc': 'the height of the customer in cm'
    },
    {
      'name': 'weight',
      'type': 'float',
      'doc': 'the weight of the customer in kg'
    },
    {
      'name': 'emails_on',
      'type': 'boolean',
      'doc': 'whether or not to email them ',
      default: true
    }
  ]
}
```

#### Creating Avro Objects via Java

- `GenericRecord`, `SpecificRecord` `Avro Reflection` are three ways to create valid avro records/objects
- The `GenericRecord` interface is the simplest way to create an Avro object
    - It is done by referencing an avro schema file or
    - By Strings containing the schema
    - Not the best way to use avro has Runtime failures can occur
    - Good for when you want to write generic code based on property names rather than classes and their fields, think MongoDB `Document` types and their properties
- The `SpecificRecord` is the preferred method to create avro objects
  - Will require build tool plugins to read avro schemas and generate avro compliant classes (look at the `pom.xml` plugins)
  - In this case we're using `avro-maven-plugin` plugin to generate the classes defined in the schema
  - Also the `build-helper-maven-plugin` plugin is used to mark directories as sources so that intellij can find the generated classes
  - Using `SpecificRecord` will give you typed classes so that you can use setter methods to set values and in doing so, you get compile time errors instead of runtime ones
- When using the `DataFileWriter` class to persist the avro records, it stores it in bytes
  - It will be similar with Kafka, in that we write the avro records in byte form direct to a kafka topic + a schema registry
- `Avro Reflection` allows you to create the Java class & object first, then generates the schema from the object

```java

class GenericExample {

  public static void main(String[] args) {

    //CREATE THE SCHEMA
    final Schema schema = parser.parse("{\n"
        + "      \"type\": \"record\",\n"
        + "      \"namespace\": \"com.paulhoang\",\n"
        + "      \"name\": \"Student\",\n"
        + "      \"doc\": \"Schema that represents a student\",\n"
        + "      \"fields\": [\n"
        + "        { \"name\": \"firstName\", \"type\": \"string\", \"doc\": \"Students first name\"},\n"
        + "        { \"name\": \"lastName\", \"type\": \"string\", \"doc\": \"Students last name\"},\n"
        + "        { \"name\": \"age\", \"type\": \"int\", \"doc\": \"Students age\"},\n"
        + "        { \"name\": \"campus\", \"type\": \"string\", \"doc\": \"Students main campus\", \"default\": \"London\"}\n"
        + "      ]\n"
        + "    }"); //you can parse a file or a string here

    //CREATE RECORDS
    GenericRecordBuilder studentBuilder1 = new GenericRecordBuilder(schema);
    studentBuilder1.set("firstName", "bob");
    studentBuilder1.set("lastName", "meeesiks");
    studentBuilder1.set("age", 30);
    studentBuilder1.set("campus", "Liverpool");

    final Record studentRecord1 = studentBuilder1.build();

    //WRITE RECORDS TO FILE, this file will now represent an avro record
    DatumWriter<Record> writer = new GenericDatumWriter<>(schema);
    try (DataFileWriter<Record> dataFileWriter = new DataFileWriter<>(writer)) {
      System.out.println("Writing to file");
      dataFileWriter.create(schema, new File("student-generic.avro"));
      dataFileWriter.append(studentRecord1);
    } catch (IOException e) {
      e.printStackTrace();
    }

    //READ THE AVRO RECORD FILE
    final File studentRecord = new File("student-generic.avro");
    DatumReader<Record> reader = new GenericDatumReader<>();
    try (DataFileReader<Record> fileRecordReader = new DataFileReader<>(studentRecord, reader)) {
      for (Record record : fileRecordReader) {
        System.out.println("Record from file:");
        System.out.println(record);

        //you can do things with the record
        System.out.println("getting the first name of the record: " + record.get("firstName"));
        //will return null if property does not exist
        System.out.println(
            "getting the non existing property of the record: " + record.get("blah"));
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
```

```java
public class SpecificRecordExample {

  public static void main(String[] args) {
    Student.Builder studentBuilder = Student.newBuilder();
    final Student student = studentBuilder
        .setFirstName("Paul")
        .setLastName("Hoang")
        .setAge(36)
        .setCampus("Westminster")
        .build();

    //WRITE SPECIFIC RECORD TO FILE
    DatumWriter<Student> writer = new SpecificDatumWriter<>(
        Student.class);//we don't have a schema but the generated class
    try (DataFileWriter<Student> fileWriter = new DataFileWriter<>(writer)) {
      fileWriter.create(student.getSchema(), new File("student-specific.avro"));
      fileWriter.append(student);
    } catch (IOException e) {
      e.printStackTrace();
    }

    //READ RECORD FROM AVRO FILE
    DatumReader<Student> reader = new SpecificDatumReader<>(Student.class);
    try (DataFileReader<Student> fileReader = new DataFileReader<>(
        new File("student-specific.avro"), reader)) {
      for (Student student1 : fileReader) {
        System.out.println(student1);

        //we can even get properties of a student in a type safe way
        System.out.println(student1.getFirstName());
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
```

```java
import com.paulhoang.Student;
import org.apache.avro.file.DataFileWriter;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.reflect.Nullable;
import org.apache.avro.reflect.ReflectDatumWriter;

class ReflectionExample {

  class Student {

    private String firstName;
    @Nullable
    private String nickName;
    //...
  }

  public static void main(String[] args) {
    Schema schema = ReflectData.get().getSchema(Student.class);
    File file = new File("student-reflection.avro");
    DatumWriter<Student> writer = new ReflectDatumWriter<>(com.paulhoang.Student.class);
    DataFileWriter<com.paulhoang.Student> dataWriter = new DataFileWriter<>(writer);
    dataWriter.append(new com.paulhoang.Student(...));
  }
}

```

#### Evolving schemas

- Avro helps with changes to requirements and data by allowing schema evolution
- Schema evolution is very important and it must be done in a non-breaking way (breaking for existing clients)
- In general, there are 4 different kinds of schema evolution
  - `Backwards` = where a newer schema can be used to read older data. e.g. v2 schema can read v1 data. This is when you've updated a consumer first to use the new schema while still consuming old data
  - `Forwards` = where an old schema can be used to read new data. e.g. v1 schema can read v2 data. This is typically important for clients using old schemas that don't change often. Where you only change your producing service and not the consuming service
  - `Full` = where the schema can be both backwards and forwards compatible, this is what you want all the time
  - `Breaking` = where it doesn't support any of the above

- You can achieve backwards by not deleting any old fields and any new ones could have default values
- You can achieve forwards by adding new data, any fields not in the old schema will be ignored
- Breaking can be done by adding or removing elements from an ENUM, changing types of a field, renaming fields
- Some tips on writing schemas
  - Make PK's required with no defaults
  - Provide default values for fields that could potentially be removed in the future (removing fields that have default values is ok)
  - Be very careful with enum types as they can't change (add or remove)
  - Never rename fields
  - Always give default values
  - Never delete required fields 
- Steps to evolving schemas
  - Forwards compatible change (more common): update your producer to V2 (consumers will be able to read with V1 schema), then update the consumers to V2
  - Backwards compatible change (less common): update your consumers to V2 (consumer will be able to read V1 data) then update the producer to V2

#### How does it work?

- When sending a message with Avro...
1. Your producer will first send the schema to the `Schema Registry`
2. Then your producer will send the data to the Kafka broker / topic
3. The consumer of the topic will then get the `schema` from the `Schema Registry`
4. Then the consumer will read the data off the topic, validating the data with the schema

##### How does it work? More Details

- The `KafkaAvroSerializer` does all of the following work and the `KafkaAvroDeserializer` does the reading bit
1. When the data is sent to kafka, the Java app will first send the schema to the registry
   1. If the registry doesn't already have it, it stores it and responds with a schema ID
   2. If it already exists, it just returns the schema ID
2. The Java program then prepares the message to be sent to Kafka
   1. It removes the schema record from the message
   2. Adds a `magic byte` to the beginning of the message. This byte a value that represents the schema version number
   3. Adds the schema id after the byte
   4. Then adds the `Avro content` (the message body) then sends it

- Doing all the above allows the consumer to work out the version and what schema to use to process the message
- Doing this also shrinks down the message as your not copying the entire `Avro schema` onto all messages but only a reference using an ID

#### Schema Registry

- Opensource project
- The features of the Confluent Schema registry
  - A central place to store all the avro schemas
  - Enforce backwards, forwards, full compatability
  - Decrease the size of the message payloads by sending the schema to the schema registry and the data to the broker, same with the consumer
  - Allows you to get, add, remove, update schemas through a REST API
  - 

#### Confluent Schema Registry curl commands, its restful so you can do deletes via a DELETE HTTP method if desired
```
curl http://localhost:8081/subjects                                 - get a list of stored avro schemas 
curl http://localhost:8081/subjects/{schema-name}/versions          - get a list of versions for the specified schemas
curl http://localhost:8081/subjects/{schema-name}/versions/1        - get the specified avro schema version 
curl http://localhost:8081/subjects/customer-value/versions/latest  - get the latest version of the specified avro schema
curl http://localhost:8081/schemas/ids/{id}
```

- you can view the schemas in browser, using the above url's
- There are two ways of deleting schema's, soft and hard deletes
  - soft marks the schema as deleted but doesn't actual remove it, at this point it can still be recovered
  - hard permanently removes it, you first need to do a soft delete before you can do a hard

```
curl -X DELETE http://localhost:8081/subjects/{schema-name}                  - soft delete a schema
curl -X DELETE "http://localhost:8081/subjects/{schema-name}?permanent=true" - hard delete
```

#### Work and pipelines

- If possible use `SpecificRecords` this will generate the java classes for you
- In CICD pipelines, you should try and validate the `avro schema` file `.avsc` with the schema registry
- If its valid, build the project to generate the Java `SpecificRecord` classes/jars
- Upload the jars to a registry so that other consumers could use it


#### Confluent REST proxy

- Not all languages/framewors/libraries have good support for Avro
- So Confluent made the REST proxy to allow users to send avro compliant data to kafka via the proxy
  - It works by sending the kafka data with the schema to the proxy by HTTP POST and the proxy will then send the data onto kafka
  - The consumers do the same thing but use HTTP GET with the REST proxy which will also retrieve the data from kafka
- The proxy is actually integrated with the schema registry so its not another component to install and maintain
- Using the proxy means using HTTP which will mean there are performance implications. Some 3-4X slower
- When making a REST request to the proxy, you will need to provide a `Content-Type` and `Accept` header too.
- Both headers should have the format:
  - `application/vnd.kafka.<EMBEDDED_FORMAT>.<API_VERSION>+<SERIALIZATION_FORMAT>`
  - Where `EMBEDDED_FORMAT` is `json`, `binary` or `avro`
  - The API version should always be `V2`. `V1` was pre kafka 0.8 so dont use that
  - `SERIALIZATION_FORMAT` should always be `json`
- There are a number of operations you can do with the REST proxy but you can't do everything yet
  - GET topics @ `/topics`
  - GET specific topic @ `/topics/<TOPIC_NAME>`
  - With the `landoop/fast-data-dev` docker image running, you can make requests to `http://localhost:8082`
- When sending data using the REST proxy, you have 3 choices when it comes to data format
  - binary (in base64)
  - json
  - avro (json encoded)
- Batching is also supported in produce request


#### Misc

- `.avsc` are the avro schema files which is basically json files
- You can read avro record files by using the avro tools
  - Download it from maven central (its a jar) and put it as an alias e.g. `alias avrotools=java -jar /Users/paul/Dev/Software/avro-tools-1.10.2/avro-tools-1.10.2.jar`
  - run it like: `avrotools from tojson --pretty student-generic.avro` this will read the file and output to json
  - You can also get the schema too with the `getschema` option
- Download the `Confluent Platform` binary for its avro tools such as
  - `kafka-avro-console-consumer`
  - `kafka-avro-console-producer`

#### Kafka Connect
- Kafka has a 2 main API's Source and Sink
- Source connector APIs read data from external systems and inputs into kafka
- Sink connector APIs takes data from kafka and inserts it into an external system
- There are a number of OOTB source connectors, some of which are:
  - FileStreamSourceConnector: read data from a file and push it to kafka
  - TwitterSourceConnector: read data from twitter and into kafka
- Examples of sink connectors:
  - ElasticSearchSinkConnector
  - JDBCSinkerConnector
- A Kafka connect cluster can have multiple configured connectors
  - These connectors are effectively a Java Jar
  - A connector with configuration becomes a `Task`
  - A `Job` configuration can spin up multiple `Tasks`
  - These tasks are run by the workers in the cluster
- Kafka connect provides a REST API for management of the cluster
- Its this API you use to manage connectors if you don't have a UI for the cluster
  - You can do things like get the `Worker` information
  - List all workers
  - Get active connections
  - CRUD Tasks and configs
  - Pause/resume connectors
  - Get connector status

#### Architecture
- A Kafka cluster is made of out brokers (servers)
- Just like a Kafka cluster, you need a `Connect Cluster` to use the connect API which is made of worker nodes
  - These workers take a connector and configuration the pull from your source and push data to Kafka
  - Then the streams api is used to transform enrich etc the data and push back to Kafka
  - Then with the Sink API and config, the worker pulls data from Kafka and pushes it to a destination such as ES/DB
- A single `Worker` will run on a single server
- `Workers` can run as a single process or in a cluster (distributed mode)
  - In single process mode:
    - A single worker will run all of your tasks
    - Configuration is all bundled with the process
    - Can be used to dev/testing
    - Is not Fault tolerant and not easily monitored
    - Logs are in the terminal
  - In Distributed mode:
    - You have multiple workers (servers)
    - Configurations is given via REST
    - Can be scaled
    - Fault tolerant and tasks are replicated and moved around (rebalanced)
    - If your using landoop UI you can view logs in <HOST>:3030/logs/

#### Source connector

Single process mode
---

- When running in single process mode, you need to have a `workers.properties` file that details things like the `Key` and `Value` converters
- You will need to have the `<CONNECTOR_NAME>.properties` file for the configuration for the connector
  - The exact configuration options are detailed out in the connectors website
  - For every single connector you need at minimum the `name`, `connector.class` and `tasks.max` property
    - `name` is the name for the connector, all connectors will need a different name. its used for offset management and groupids etc
    - `connector.class` tells kafka what to actually run, this is the full name of the connector class with package
    - `tasks.max` the max amount of connectors to run. this is usually one for source connectors and more for sinks
  - If you look at the main source code to a connector, you would normally see the properties that connector uses sent to the `ConfigDef` object type
  - For the file connector, there is also the `topic` and `file` properties
    - `file` is the name of the source file, relative to the properties file
    - `topic` is the topic to which the contents go to
- For the example in the code directory
  - `docker run --rm -it -v "$(pwd)":/tutorial --net=host landoop/fast-data-dev:cp3.3.0 bash`
  - The above code will run the image in iteractive mode and mount a volume of the current directory to `/tutorial`
  - Running the following will create a standalone connector `connect-standalone worker.properties file-stream-demo-standalone.properties`
  - If you the exit the connector, it will create a `standalone.offsets` file that will store the offset so it will know where to resume from for the file

Distributed mode
---

- You can create a distributed connector from the UI and code
  - You can create it using the text input, view the required properties and validate the config in the UI
- When running the file source connector, the cluster would need to have access to the file. The easiest way to give access is to copy the file there (into the docker container)

#### Sink Connectors
- Sink connectors are connectors that take data from kafka and insert it into an external system

#### Creating Your own connector
- You can use the architype defined here: `https://github.com/jcustenborder/kafka-connect-archtype`
- The bare minimum defined in the readme is

```
mvn archetype:generate \
    -DarchetypeGroupId=com.github.jcustenborder.kafka.connect \
    -DarchetypeArtifactId=kafka-connect-quickstart \
    -DarchetypeVersion=2.4.0
```

- You can use the above fields in Intellij's create new from for maven `create from archetype` then `add achetype`
- Connectors consist of mainly 3 classes, the connector class, the config class and the `Task` class
  - The config class typically extends the `AbstractConfig` class
  - While the connector class, depending on the type will extend `SourceConnector`, `SinkConnector` etc
  - The `Task` class extends `SourceTask` and `SinkTask` and is referenced in the Connector classes `taskClass` method
- You will need to think about the configuration options for your connector, these get provided to the `ConfigDef`
  - There are both `optional` and `required` types of properties
  - Properties can be validated by `types` and `constraints`
- Example of `ConfigDef`
```
ConfigDef conf = new ConfigDef()
                      .define("property_key", Type.String, Importance.HIGH, "property_value")
                      .define("another_key", Type.INT, new BatchSizeValidator(), Importance.LOW, "value");
```

- You could also send a validator to the definition method (BatchSizeValidator in this case) these will need to implement the `ConfigDef.Validator` interface
- Source Connector methods
  - `start`       : A place to setup the connector, so things like connecting to a DB
  - `taskClass`   : return the Class of the task relating to this connector
  - `taskConfigs` : return a list of maps of the original config. `config.originalStrings`
  - `stop`        : Like a deconstruction method, do things to clean up, like close DB connections
  - `config`      :

##### Connect Schemas
- You can define a schema in the Connect API that will allow you to specify the format/structure of the messages
- It will eventually convert the data to JSON or `Avro`
- It's something that should happen 

#### Misc
- Connectors can be found on the hub: https://www.confluent.io/hub/
  - Or on google
