## How to run it.

1. Start a local Kafka broker (the official Apache Kafka image starts a single-node KRaft broker with the default configuration):
This command break down is in [Notes.md](Notes.md)

   ```bash
    docker network create kafka-net
   
   docker run -d --rm --name kafka \
     --network kafka-net \
     -p 19092:19092 \
     -e KAFKA_NODE_ID=1 \
     -e KAFKA_PROCESS_ROLES=broker,controller \
     -e KAFKA_LISTENERS=DOCKER://:9092,CONTROLLER://:9093,HOST://:19092 \
     -e KAFKA_ADVERTISED_LISTENERS=DOCKER://kafka:9092,HOST://localhost:19092 \
     -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=DOCKER:PLAINTEXT,CONTROLLER:PLAINTEXT,HOST:PLAINTEXT \
     -e KAFKA_CONTROLLER_LISTENER_NAMES=CONTROLLER \
     -e KAFKA_CONTROLLER_QUORUM_VOTERS=1@kafka:9093 \
     -e KAFKA_INTER_BROKER_LISTENER_NAME=DOCKER \
     -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
     apache/kafka:4.4.0
   
   docker run -d --rm --name kafka-ui \
     --network kafka-net \
     -p 8081:8080 \
     -e KAFKA_CLUSTERS_0_NAME=local \
     -e KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS=kafka:9092 \
     provectuslabs/kafka-ui:latest
   ```
   Open the Kafka UI at http://localhost:8081 and click on the `local` cluster to see the topics and messages.


2. In another terminal, start Spring Boot:

   ```bash
   mvn spring-boot:run
   ```

3. Publish an order:

   ```bash
   curl --location 'http://localhost:8080/api/v1/event/user'
   ```
   
   ```bash
   curl --location 'http://localhost:8080/api/v1/event/publish' \
   --header 'Content-Type: application/json' \
   --data '{
   "id": 10,
   "message": "Hello"
   }'
   ```
   
4. Stop Containers:

   ```bash
   docker stop kafka kafka-ui
   docker network rm kafka-net
   ```