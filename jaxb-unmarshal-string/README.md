# JAXB Unmarshal XML String Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jaxb-unmarshal-string/)._

This guide walks you through turning an XML document that you have as a `String` into a Java object with [Jakarta XML Binding](https://jakarta.ee/specifications/xml-binding/) (JAXB).

## What You Will Build

You will build a small Java class that unmarshals the XML of a car into a `Car` object, and tests that check the result, including what happens with XML that JAXB can't map or can't parse.

## What You Need

* About 7 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Nothing else: the Maven wrapper downloads Maven for you.

> [!TIP]
> If you want to learn more about JAXB, head over to the [JAXB tutorials page](../README.md).

## General Project Overview

Tools used:

* Jakarta XML Binding 4.0
* Eclipse Implementation of JAXB 4.0
* SLF4J 2.0
* Logback 1.6
* JUnit 6.1
* AssertJ 3.27
* Java 25
* Maven 3.10 (provided by the Maven wrapper)

Our project has the following directory structure:

```text
jaxb-unmarshal-string
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/jaxb
    │   │   ├── CarUnmarshaller.java
    │   │   └── model
    │   │       └── Car.java
    │   └── resources
    │       └── logback.xml
    └── test/java/com/codenotfound/jaxb
        └── CarUnmarshallerTest.java
```

## Maven Setup

Since Java 11 the JDK no longer contains JAXB, so you add it as two dependencies:

* `jakarta.xml.bind-api` is the API: the `jakarta.xml.bind` classes and annotations that our code uses.
* `jaxb-runtime` is the [Eclipse Implementation of JAXB](https://eclipse-ee4j.github.io/jaxb-ri/), the implementation that `JAXBContext` finds at runtime. Our code doesn't use its classes, so it has the `runtime` scope.
* `slf4j-api` is the [SLF4J](https://www.slf4j.org/manual.html) logging API that our code logs with, and `logback-classic` is [Logback](https://logback.qos.ch/manual/introduction.html), the implementation that writes the log lines. Again, only the API is needed to compile.

The tests use [JUnit](https://docs.junit.org/current/) and [AssertJ](https://docs.assertj.dev/assertj-core/3.27/). The versions are properties, so you can see and change them in one place.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.codenotfound</groupId>
  <artifactId>jaxb-unmarshal-string</artifactId>
  <version>0.0.1-SNAPSHOT</version>

  <name>jaxb-unmarshal-string</name>
  <description>JAXB Unmarshal XML String Example</description>
  <url>https://github.com/code-not-found/jaxb/tree/master/jaxb-unmarshal-string</url>

  <properties>
    <java.version>25</java.version>
    <maven.compiler.release>${java.version}</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

    <jakarta.xml.bind-api.version>4.0.6</jakarta.xml.bind-api.version>
    <jaxb-runtime.version>4.0.10</jaxb-runtime.version>
    <slf4j.version>2.0.20</slf4j.version>
    <logback.version>1.6.10</logback.version>
    <junit.version>6.1.3</junit.version>
    <assertj.version>3.27.7</assertj.version>

    <maven-compiler-plugin.version>3.16.0</maven-compiler-plugin.version>
    <maven-surefire-plugin.version>3.7.0</maven-surefire-plugin.version>
  </properties>

  <dependencyManagement>
    <dependencies>
      <dependency>
        <groupId>org.junit</groupId>
        <artifactId>junit-bom</artifactId>
        <version>${junit.version}</version>
        <type>pom</type>
        <scope>import</scope>
      </dependency>
    </dependencies>
  </dependencyManagement>

  <dependencies>
    <!-- the API: the jakarta.xml.bind classes and annotations the code uses -->
    <dependency>
      <groupId>jakarta.xml.bind</groupId>
      <artifactId>jakarta.xml.bind-api</artifactId>
      <version>${jakarta.xml.bind-api.version}</version>
    </dependency>
    <!-- the implementation: found by JAXBContext at runtime -->
    <dependency>
      <groupId>org.glassfish.jaxb</groupId>
      <artifactId>jaxb-runtime</artifactId>
      <version>${jaxb-runtime.version}</version>
      <scope>runtime</scope>
    </dependency>
    <!-- logging: the SLF4J API in the code, Logback as the implementation -->
    <dependency>
      <groupId>org.slf4j</groupId>
      <artifactId>slf4j-api</artifactId>
      <version>${slf4j.version}</version>
    </dependency>
    <dependency>
      <groupId>ch.qos.logback</groupId>
      <artifactId>logback-classic</artifactId>
      <version>${logback.version}</version>
      <scope>runtime</scope>
    </dependency>

    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.assertj</groupId>
      <artifactId>assertj-core</artifactId>
      <version>${assertj.version}</version>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-compiler-plugin</artifactId>
        <version>${maven-compiler-plugin.version}</version>
      </plugin>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-surefire-plugin</artifactId>
        <version>${maven-surefire-plugin.version}</version>
      </plugin>
    </plugins>
  </build>

</project>
```

> [!NOTE]
> Older code uses `javax.xml.bind`. Jakarta XML Binding 3.0 moved the API to the `jakarta.xml.bind` package, so when you upgrade, you change the imports and replace any `javax.xml.bind:jaxb-api` and JAXB 2 implementation dependencies with the two above.

## The Car Model

JAXB needs to know how the XML maps to the class. `@XmlRootElement` says that a `car` element can be the root of an XML document, and maps it to the `Car` class.

`@XmlAccessorType(XmlAccessType.FIELD)` makes JAXB read and write the fields directly, so the class needs no setters. The `id` field becomes an XML attribute, `make` and `manufacturer` become child elements. The `toString()` method is for the log.

```java
package com.codenotfound.jaxb.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "car")
@XmlAccessorType(XmlAccessType.FIELD)
public class Car {

  @XmlAttribute
  private String id;

  @XmlElement
  private String make;

  @XmlElement
  private String manufacturer;

  public String getId() {
    return id;
  }

  public String getMake() {
    return make;
  }

  public String getManufacturer() {
    return manufacturer;
  }

  @Override
  public String toString() {
    return "Car[id=" + id + ", make=" + make + ", manufacturer=" + manufacturer + "]";
  }
}
```

> [!NOTE]
> A Java record would be a natural fit for `Car`, but JAXB can't create one: it needs a no-arg constructor and assigns the fields afterwards. With a record, `JAXBContext.newInstance()` fails with an `IllegalAnnotationsException` saying that the class "does not have a no-arg default constructor".

## Unmarshal the XML String

The `Unmarshaller` has no `unmarshal(String)` method: it reads XML from a `File`, a `URL`, an `InputStream`, a `Reader`, a `Source` and a few more. So wrap the XML in a `StringReader` and pass that to `unmarshal(Reader)`.

The unmarshaller returns an `Object`, so we cast it to `Car`. Then we log the result.

```java
package com.codenotfound.jaxb;

import java.io.StringReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.codenotfound.jaxb.model.Car;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

public class CarUnmarshaller {

  private static final Logger LOGGER = LoggerFactory.getLogger(CarUnmarshaller.class);

  // thread-safe and expensive to create: create it once and reuse it
  private final JAXBContext jaxbContext;

  public CarUnmarshaller() throws JAXBException {
    jaxbContext = JAXBContext.newInstance(Car.class);
  }

  public Car unmarshal(String xml) throws JAXBException {
    // not thread-safe, but cheap to create: create one per call
    Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

    Car car = (Car) unmarshaller.unmarshal(new StringReader(xml));

    LOGGER.info("unmarshalled {}", car);
    return car;
  }
}
```

Creating a `JAXBContext` is expensive: JAXB inspects the classes and their annotations to build the mapping. The context is thread-safe, so create it once and reuse it. An `Unmarshaller` isn't thread-safe, but cheap to create, so create a new one every time. The [Performance and thread-safety section](https://eclipse-ee4j.github.io/jaxb-ri/4.0.10/docs/ch03.html#other-miscellaneous-topics-performance-and-thread-safety) of the JAXB user guide explains this in more detail.

## Logging

The `logback.xml` in `src/main/resources` configures Logback: it writes log lines to the console, shows only warnings and errors of libraries, and the `INFO` lines of our own `com.codenotfound` code.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>

  <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
    <encoder>
      <pattern>%d{HH:mm:ss.SSS} %-5level [%thread] %logger{36} - %msg%n</pattern>
    </encoder>
  </appender>

  <logger name="com.codenotfound" level="INFO" />

  <root level="WARN">
    <appender-ref ref="CONSOLE" />
  </root>

</configuration>
```

## Testing the Unmarshaller

The test passes the XML of a Passat as a text block and checks the fields of the `Car` that comes out.

```java
  private static final String XML = """
      <?xml version="1.0" encoding="UTF-8"?>
      <car id="ABC-123">
        <make>Passat</make>
        <manufacturer>Volkswagen</manufacturer>
      </car>
      """;

  private CarUnmarshaller carUnmarshaller;

  @BeforeEach
  void setUp() throws JAXBException {
    carUnmarshaller = new CarUnmarshaller();
  }

  @Test
  void unmarshal() throws JAXBException {
    Car car = carUnmarshaller.unmarshal(XML);

    assertThat(car.getId()).isEqualTo("ABC-123");
    assertThat(car.getMake()).isEqualTo("Passat");
    assertThat(car.getManufacturer()).isEqualTo("Volkswagen");
  }
```

For a quick one-off, the `JAXB` class has static convenience methods that do all of this in one line, without a cast:

```java
    Car car = JAXB.unmarshal(new StringReader(XML), Car.class);
```

Its [Javadoc](https://jakarta.ee/specifications/xml-binding/4.0/apidocs/jakarta.xml.bind/jakarta/xml/bind/JAXB.html) warns that "the performance is not necessarily optimal", and it wraps errors in an unchecked `DataBindingException` instead of a `JAXBException`. In real code, use a `JAXBContext` as above.

### When the XML Doesn't Fit

Unmarshalling fails with an `UnmarshalException` in two cases. The first is a root element that the `JAXBContext` doesn't know:

```java
  @Test
  void unmarshalAnUnknownRootElement() {
    String xml = "<truck id=\"DEF-456\"><make>Actros</make></truck>";

    assertThatThrownBy(() -> carUnmarshaller.unmarshal(xml))
        .isInstanceOf(UnmarshalException.class)
        .hasMessageContaining("unexpected element (uri:\"\", local:\"truck\")");
  }
```

The full message also lists the root elements it expected:

```text
jakarta.xml.bind.UnmarshalException: unexpected element (uri:"", local:"truck"). Expected elements are <{}car>
```

The second is XML that isn't well-formed. The `UnmarshalException` then has no message of its own: the error of the XML parser is its cause.

```java
  @Test
  void unmarshalMalformedXml() {
    String xml = "<car id=\"ABC-123\"><make>Passat</car>";

    assertThatThrownBy(() -> carUnmarshaller.unmarshal(xml))
        .isInstanceOf(UnmarshalException.class)
        .cause()
        .isInstanceOf(SAXParseException.class)
        .hasMessageContaining("</make>");
  }
```

```text
jakarta.xml.bind.UnmarshalException
 - with linked exception:
[org.xml.sax.SAXParseException; lineNumber: 1; columnNumber: 33; The element type "make" must be terminated by the matching end-tag "</make>".]
```

The test only checks for `</make>`: the JDK translates the parser messages into a few languages, such as German, French and Japanese, so on such a system the rest of the message is different.

Run the tests with the Maven wrapper:

```shell
./mvnw test
```

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.codenotfound.jaxb.CarUnmarshallerTest
18:42:51.762 INFO  [main] c.codenotfound.jaxb.CarUnmarshaller - unmarshalled Car[id=ABC-123, make=Passat, manufacturer=Volkswagen]
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.352 s -- in com.codenotfound.jaxb.CarUnmarshallerTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
```

Only the `unmarshal()` test logs a car: in the other tests unmarshalling fails before the log statement, and the `JAXB` helper class doesn't use our code.

In this tutorial you learned how to unmarshal an XML `String` with a `StringReader`, why you create the `JAXBContext` only once, and which exceptions tell you that the XML doesn't fit.

Next, find out what to do when a class has no `@XmlRootElement` annotation in the [JAXB Missing @XmlRootElement Example](../jaxb-missing-rootelement/README.md).

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jaxb/issues).
