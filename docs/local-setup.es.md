# Guía de ejecución local

## 1. Requisitos previos

- Java 26.
- Apache Kafka instalado en `C:\kafka`.
- MySQL en funcionamiento.
- Maven Wrapper (incluido en ambos módulos).

## 2. Configurar MySQL

Ejecutar el script `database/create_tables.sql` para crear la base de datos `banking_transactions` y sus tablas correspondientes.

Configurar las variables de entorno desde la terminal donde se ejecutará `banking-consumer`:

```powershell
$env:BANKING_DB_USERNAME = "TU_USUARIO"
$env:BANKING_DB_PASSWORD = "TU_CONTRASEÑA"
```

## 3. Inicializar Kafka

Este paso solo es necesario la primera vez o cuando se haya eliminado el almacenamiento anterior.

```powershell
cd C:\kafka
.\bin\windows\kafka-storage.bat random-uuid
```

Sustituir `UUID_GENERADO` por el identificador obtenido:

```powershell
.\bin\windows\kafka-storage.bat format --standalone -t "UUID_GENERADO" -c .\config\server.properties
```

## 4. Arrancar Kafka

Terminal 1:

```powershell
cd C:\kafka
.\bin\windows\kafka-server-start.bat .\config\server.properties
```

## 5. Crear los topics

Si todavía no existen, abrir otra terminal y ejecutar:

```powershell
cd C:\kafka
```

**Topic de solicitudes:**

```powershell
.\bin\windows\kafka-topics.bat --create --topic transaction-requests --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

**Topic de resultados:**

```powershell
.\bin\windows\kafka-topics.bat --create --topic transaction-results --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

**Comprobar los topics:**

```powershell
.\bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092
```

## 6. Arrancar Banking Consumer

Terminal 2, desde la raíz del repositorio:

```powershell
cd banking-consumer
.\mvnw.cmd spring-boot:run
```

## 7. Arrancar Banking Producer

Terminal 3, desde la raíz del repositorio:

```powershell
cd banking-producer
.\mvnw.cmd spring-boot:run
```

Mantener Kafka y ambas aplicaciones en ejecución durante las pruebas.

## 8. Ejecutar Spring Batch

Opcionalmente, ejecutar `database/insert_batch_test_data.sql` para generar datos de prueba.

Desde el directorio `banking-consumer`, con las variables de entorno de MySQL configuradas:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=batch"
```

Los informes se generan en `banking-consumer/batch-transaction-reports`.

## 9. Reiniciar el almacenamiento de Kafka

Utilizar este procedimiento únicamente en el entorno local cuando sea necesario reiniciar Kafka desde cero.

1. Detener Kafka y ambas aplicaciones.
2. Comprobar el directorio de almacenamiento configurado en `server.properties`.
3. Si corresponde a `C:\tmp\kraft-combined-logs`, ejecutar:

```powershell
Remove-Item -Recurse -Force "C:\tmp\kraft-combined-logs"
```

4. Repetir los pasos de inicialización, arranque y creación de topics.

**Advertencia:** este procedimiento elimina los mensajes, topics y offsets almacenados en Kafka. No elimina los datos de MySQL.