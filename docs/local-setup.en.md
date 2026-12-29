# Local Setup Guide

## 1. Prerequisites

- Java 26.
- Apache Kafka installed in `C:\kafka`.
- MySQL running.
- Maven Wrapper (included in both modules).

## 2. Configure MySQL

Run the `database/create_tables.sql` script to create the `banking_transactions` database and its corresponding tables.

Configure the environment variables in the terminal where `banking-consumer` will be executed:

```powershell
$env:BANKING_DB_USERNAME = "YOUR_USERNAME"
$env:BANKING_DB_PASSWORD = "YOUR_PASSWORD"
```

## 3. Initialize Kafka

This step is only required when initializing Kafka for the first time or after deleting its previous storage.

```powershell
cd C:\kafka
.\bin\windows\kafka-storage.bat random-uuid
```

Replace `GENERATED_UUID` with the generated identifier:

```powershell
.\bin\windows\kafka-storage.bat format --standalone -t "GENERATED_UUID" -c .\config\server.properties
```

## 4. Start Kafka

Terminal 1:

```powershell
cd C:\kafka
.\bin\windows\kafka-server-start.bat .\config\server.properties
```

## 5. Create the Topics

If the topics do not already exist, open another terminal and run:

```powershell
cd C:\kafka
```

**Transaction requests topic:**

```powershell
.\bin\windows\kafka-topics.bat --create --topic transaction-requests --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

**Transaction results topic:**

```powershell
.\bin\windows\kafka-topics.bat --create --topic transaction-results --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

**Verify the topics:**

```powershell
.\bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092
```

## 6. Start Banking Consumer

Terminal 2, from the repository root:

```powershell
cd banking-consumer
.\mvnw.cmd spring-boot:run
```

## 7. Start Banking Producer

Terminal 3, from the repository root:

```powershell
cd banking-producer
.\mvnw.cmd spring-boot:run
```

Keep Kafka and both applications running throughout the tests.

## 8. Run Spring Batch

Optionally, run `database/insert_batch_test_data.sql` to generate test data.

From the `banking-consumer` directory, with the MySQL environment variables configured:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=batch"
```

Reports are generated in `banking-consumer/batch-transaction-reports`.

## 9. Reset Kafka Storage

Use this procedure only in the local environment when Kafka needs to be initialized from scratch.

1. Stop Kafka and both applications.
2. Check the storage directory configured in `server.properties`.
3. If it corresponds to `C:\tmp\kraft-combined-logs`, run:

```powershell
Remove-Item -Recurse -Force "C:\tmp\kraft-combined-logs"
```

4. Repeat the Kafka initialization, startup, and topic creation steps.

**Warning:** This procedure deletes all messages, topics, and offsets stored in Kafka. It does not delete MySQL data.