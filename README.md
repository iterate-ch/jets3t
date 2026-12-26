# JetS3t

[![Build](https://github.com/iterate-ch/jets3t/actions/workflows/build.yml/badge.svg)](https://github.com/iterate-ch/jets3t/actions/workflows/build.yml)

JetS3t is a free, open-source Java toolkit for Amazon Simple Storage Service
(Amazon S3), the Amazon CloudFront content delivery network, and Google Cloud
Storage.

This repository is a fork maintained by [iterate GmbH](https://iterate.ch) of the
[original project](http://www.jets3t.org/) by James Murty. The original web site
still hosts the [toolkit documentation](http://www.jets3t.org/toolkit/toolkit.html),
but describes the upstream releases and not this fork. The applications of the
original project (Cockpit, CockpitLite, Synchronize, Uploader and the Gatekeeper
servlet) are not part of this fork.

## Requirements

- Java 8 or later to use the library
- Maven 3.8.0 or later to build from source

## Installation

Releases are published to the iterate Maven repository, not to Maven Central:

```xml
<repositories>
    <repository>
        <id>maven.cyberduck.io-release</id>
        <url>https://s3-eu-west-1.amazonaws.com/repo.maven.cyberduck.io/releases/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>ch.iterate.s3</groupId>
        <artifactId>jets3t</artifactId>
        <version>0.9.43</version>
    </dependency>
</dependencies>
```

## Usage

```java
import org.jets3t.service.S3Service;
import org.jets3t.service.impl.rest.httpclient.RestS3Service;
import org.jets3t.service.model.S3Object;
import org.jets3t.service.security.AWSCredentials;

public class Example {
    public static void main(String[] args) throws Exception {
        S3Service service = new RestS3Service(
            new AWSCredentials("<access key>", "<secret key>"));

        // Upload an object
        service.putObject("my-bucket", new S3Object("hello.txt", "Hello World!"));

        // List the contents of a bucket
        for (S3Object object : service.listObjects("my-bucket")) {
            System.out.println(object.getKey());
        }
    }
}
```

Use `GoogleStorageService` for Google Cloud Storage and `CloudFrontService` for
Amazon CloudFront. More examples are in
[`src/org/jets3t/samples`](src/org/jets3t/samples).

## Configuration

The library reads optional configuration files from the classpath.
Example files are in the [`configs`](configs) directory:

| File | Purpose |
| --- | --- |
| `jets3t.properties` | Low-level toolkit configuration |
| `mime.types` | Maps file extensions to content types (included in the JAR) |
| `commons-logging.properties` | Selects the logging implementation. The example selects Log4J, which you need to add to the classpath |
| `log4j.properties` | Logging settings when using Log4J |
| `simplelog.properties` | Logging settings when using SimpleLog |

Requests are signed with AWS signature version 2 by default, with a retry using
version 4 if S3 reports that it is required. To always use version 4, set this in
`jets3t.properties`:

```properties
storage-service.request-signature-version=AWS4-HMAC-SHA256
```

## Building from source

```bash
mvn verify -DskipTests
```

This creates the library JAR in `target`.

Many of the tests access live services and need credentials. To run them, copy
[`configs/test.properties`](configs/test.properties) to the project root, fill in
your credentials, and run `mvn test`. Do not commit that file.

## Release notes

See the [commit history](https://github.com/iterate-ch/jets3t/commits/master) for
changes in this fork. [RELEASE_NOTES.md](RELEASE_NOTES.md) covers the
original project up to version 0.9.4.

## License

JetS3t is licensed under the [Apache License, Version 2.0](LICENSE-2.0.txt). See
[NOTICE.txt](NOTICE.txt) for attributions.
