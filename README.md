## Learning Kafka

#### Commands
- `kafka-topics --create --topic my-topic --partitions 3 --replication-factor 1 --zookeeper 127.0.0.1:2181`    : to create a kafka topic of `my-topic` with 3 partitions and 1 replication
- `connect-standalone <worker.properties> <connector.properties>`    : Run a connector in single process mode
- `curl -s 127.0.0.1:8083/connectors | jq`                           : return a list of installed connectors
- `curl -s -X POST -H "Content-Type: application/json" --data '{"name": "file-stream-demo-distributed", "config":{"connector.class":"org.apache.kafka.connect.file.FileStreamSourceConnector","key.converter.schemas.enable":"true","file":"demo-file.txt","tasks.max":"1","value.converter.schemas.enable":"true","name":"file-stream-demo-distributed","topic":"demo-2-distributed","value.converter":"org.apache.kafka.connect.json.JsonConverter","key.converter":"org.apache.kafka.connect.json.JsonConverter"}}' http://127.0.0.1:8083/connectors | jq`         : create a new connector


#### Kafka APIs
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
