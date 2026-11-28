 **Breaking down the Docker commands for Kafka and Kafka UI**
 
 Docker commands for running Kafka and Kafka UI can be a bit overwhelming at first, but let's break it down step by step.

This starts Kafka and Kafka UI in Docker, with one Kafka address for containers and another for apps running on your computer.

### Create the shared network

```bash
docker network create kafka-net
```

Creates a Docker network so Kafka and Kafka UI can reach each other by container name. If `kafka-net` already exists, Docker will report that; you can skip this line.

### Start Kafka

```bash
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
```

- `docker run`: creates and starts a container.
- `-d`: runs it in the background.
- `--rm`: removes the container automatically when it stops.
- `--name kafka`: names the container `kafka`.
- `--network kafka-net`: attaches it to the shared network.
- `-p 19092:19092`: makes Kafka’s host listener available at `localhost:19092` on your computer.
- `KAFKA_NODE_ID=1`: gives this Kafka node the ID `1`.
- `KAFKA_PROCESS_ROLES=broker,controller`: runs it as both a broker (handles messages) and a controller (manages cluster metadata), which is suitable for this single-node setup.
- `KAFKA_LISTENERS`: tells Kafka to listen on three ports:
    - `DOCKER` on `9092` for other containers.
    - `CONTROLLER` on `9093` for controller communication.
    - `HOST` on `19092` for clients connecting through your computer.
- `KAFKA_ADVERTISED_LISTENERS`: tells clients which addresses to use after their initial connection:
    - Containers use `kafka:9092`.
    - Programs running on your computer use `localhost:19092`.
- `KAFKA_LISTENER_SECURITY_PROTOCOL_MAP`: sets all three listeners to unencrypted `PLAINTEXT`.
- `KAFKA_CONTROLLER_LISTENER_NAMES=CONTROLLER`: identifies the controller listener.
- `KAFKA_CONTROLLER_QUORUM_VOTERS=1@kafka:9093`: identifies this node as controller `1`, reachable at `kafka:9093`.
- `KAFKA_INTER_BROKER_LISTENER_NAME=DOCKER`: tells Kafka to use the `DOCKER` listener for broker-to-broker communication.
- `KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1`: sets the replication factor for the offsets topic(--consumer_offsets).
- `apache/kafka:4.4.0`: selects the Kafka image and version.

KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 tells Kafka to create its internal **__consumer_offsets** topic with one replica.
Kafka stores consumer group information and committed message offsets in that topic. The default replication factor is 3, which requires at least three brokers. Since your local cluster has one broker, setting it to 1 lets Kafka create the topic and coordinate the consumer group.
That’s appropriate for a local single-broker setup. It provides no replica redundancy, so it’s not a production setting.

### Start Kafka UI

```bash
docker run -d --rm --name kafka-ui \
  --network kafka-net \
  -p 8081:8080 \
  -e KAFKA_CLUSTERS_0_NAME=local \
  -e KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS=kafka:9092 \
  provectuslabs/kafka-ui:latest
```

- `-d`: runs Kafka UI in the background.
- `--rm`: removes the container when it stops.
- `--name kafka-ui`: names the container `kafka-ui`.
- `--network kafka-net`: puts it on the same network as Kafka.
- `-p 8081:8080`: makes the UI available at `http://localhost:8081`.
- `KAFKA_CLUSTERS_0_NAME=local`: gives the cluster the display name `local` in the UI.
- `KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS=kafka:9092`: tells Kafka UI to connect to Kafka using its Docker-network address.
- `provectuslabs/kafka-ui:latest`: selects the Kafka UI image.

In short, use `http://localhost:8081` for the UI, `localhost:19092` for a Spring Boot app running on your computer, and `kafka:9092` for clients in containers on `kafka-net`.