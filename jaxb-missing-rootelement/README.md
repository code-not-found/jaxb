# JAXB Missing @XmlRootElement Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jaxb-missing-rootelement/)._

This guide walks you through marshalling and unmarshalling a class that has no `@XmlRootElement` annotation with [Jakarta XML Binding](https://jakarta.ee/specifications/xml-binding/) (JAXB). Without that annotation, JAXB doesn't know which XML element to use for the object, and fails.

## What You Will Build

You will build a small Java class that writes a `Car` object as XML and reads it back, although the `Car` class has no `@XmlRootElement` annotation. Tests show the errors that you get without a workaround, and check that it works with one.

## What You Need

* About 7 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Nothing else: the Maven wrapper downloads Maven for you.

This tutorial builds on the [JAXB Unmarshal XML String Example](../jaxb-unmarshal-string/README.md), which explains the dependencies and why we create the `JAXBContext` only once.

> [!TIP]
> If you want to learn more about JAXB, head over to the [JAXB tutorials page](../README.md).

## Why JAXB Needs a Root Element

Every XML document has exactly one root element. When JAXB marshals an object to XML, it needs the name of that element, and when it unmarshals, it needs to know which class belongs to the root element that it reads.

The `@XmlRootElement` annotation provides both: it maps a class to the name (and namespace) of a root element. A class without it can still be the type of a child element, but JAXB can't use it as the root on its own.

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
jaxb-missing-rootelement
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/jaxb
    │   │   ├── CarXmlMapper.java
    │   │   └── model
    │   │       └── Car.java
    │   └── resources
    │       └── logback.xml
    └── test/java/com/codenotfound/jaxb
        └── CarXmlMapperTest.java
```

## Maven Setup

The project has the same dependencies and the same `logback.xml` as the [JAXB Unmarshal XML String Example](../jaxb-unmarshal-string/README.md#maven-setup), which explains them.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.codenotfound</groupId>
  <artifactId>jaxb-missing-rootelement</artifactId>
  <version>0.0.1-SNAPSHOT</version>

  <name>jaxb-missing-rootelement</name>
  <description>JAXB Missing @XmlRootElement Example</description>
  <url>https://github.com/code-not-found/jaxb/tree/master/jaxb-missing-rootelement</url>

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

## The Car Model

The `Car` class maps its fields to XML like in the previous tutorial, but has no `@XmlRootElement` annotation.

This time we create cars ourselves, so the class has a constructor with all fields. JAXB still needs a no-arg constructor to create a `Car` when it unmarshals, but that one can be private.

```java
package com.codenotfound.jaxb.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;

// note: no @XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class Car {

  @XmlAttribute
  private String id;

  @XmlElement
  private String make;

  @XmlElement
  private String manufacturer;

  // used by JAXB when it unmarshals
  private Car() {
  }

  public Car(String id, String make, String manufacturer) {
    this.id = id;
    this.make = make;
    this.manufacturer = manufacturer;
  }
```

The getters and the `toString()` method are the same as in the previous tutorial.

## Marshal Without @XmlRootElement

Marshalling turns a Java object into XML. When we pass a `Car` to a `Marshaller` as usual, it fails:

```java
  @Test
  void marshalWithoutRootElementFails() throws JAXBException {
    Car car = new Car("ABC-123", "Passat", "Volkswagen");
    Marshaller marshaller = JAXBContext.newInstance(Car.class).createMarshaller();

    assertThatThrownBy(() -> marshaller.marshal(car, new StringWriter()))
        .isInstanceOf(MarshalException.class)
        .cause()
        .hasMessageContaining("is missing an @XmlRootElement annotation");
  }
```

The `MarshalException` has no message of its own, the reason is in its cause:

```text
jakarta.xml.bind.MarshalException
 - with linked exception:
[com.sun.istack.SAXException2: unable to marshal type "com.codenotfound.jaxb.model.Car" as an element because it is missing an @XmlRootElement annotation]
```

### Wrap the Object in a JAXBElement

A `JAXBElement` is an object together with the name of its XML element. It is what `@XmlRootElement` would otherwise provide, so the marshaller accepts it as the root:

1. Create a `QName` (qualified name) with the name of the root element: `car`. To put the element in a namespace, use the `QName(namespaceURI, localPart)` constructor.
2. Create a `JAXBElement` with that name, the class and the object.
3. Pass the `JAXBElement` to the `marshal()` method instead of the object.

The `JAXB_FORMATTED_OUTPUT` property indents the XML, so it's easier to read. We log the XML before we return it.

```java
  // the name of the root element, which Car can't provide without @XmlRootElement
  private static final QName CAR = new QName("car");

  private final JAXBContext jaxbContext;

  public CarXmlMapper() throws JAXBException {
    jaxbContext = JAXBContext.newInstance(Car.class);
  }

  public String marshal(Car car) throws JAXBException {
    Marshaller marshaller = jaxbContext.createMarshaller();
    marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);

    JAXBElement<Car> root = new JAXBElement<>(CAR, Car.class, car);

    StringWriter writer = new StringWriter();
    marshaller.marshal(root, writer);
    String xml = writer.toString();

    LOGGER.info("marshalled {} to XML:\n{}", car, xml.strip());
    return xml;
  }
```

The test checks the complete XML:

```java
  @Test
  void marshal() throws JAXBException {
    Car car = new Car("ABC-123", "Passat", "Volkswagen");

    assertThat(carXmlMapper.marshal(car)).isEqualTo(PASSAT_XML);
  }
```

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<car id="ABC-123">
    <make>Passat</make>
    <manufacturer>Volkswagen</manufacturer>
</car>
```

## Unmarshal Without @XmlRootElement

Unmarshalling turns XML into a Java object. Let's read this XML of a Golf:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<car id="DEF-456">
  <make>Golf</make>
  <manufacturer>Volkswagen</manufacturer>
</car>
```

When we pass it to an `Unmarshaller` as usual, it fails as well:

```java
  @Test
  void unmarshalWithoutRootElementFails() throws JAXBException {
    Unmarshaller unmarshaller = JAXBContext.newInstance(Car.class).createUnmarshaller();

    assertThatThrownBy(() -> unmarshaller.unmarshal(new StringReader(GOLF_XML)))
        .isInstanceOf(UnmarshalException.class)
        .hasMessageContaining("unexpected element (uri:\"\", local:\"car\")");
  }
```

The unmarshaller finds a `car` root element, but no class in the `JAXBContext` has a `@XmlRootElement` for it. So it expects no root element at all:

```text
jakarta.xml.bind.UnmarshalException: unexpected element (uri:"", local:"car"). Expected elements are (none)
```

### Tell the Unmarshaller Which Class to Create

The `Unmarshaller` has `unmarshal()` methods that take the class to create as a second argument. They read from a `Source`, a DOM `Node`, an `XMLStreamReader` or an `XMLEventReader`, so we wrap the `StringReader` in a `StreamSource`.

They return a `JAXBElement`: `getValue()` gives the `Car`, `getName()` the name of the root element that was read. We log both.

```java
  public Car unmarshal(String xml) throws JAXBException {
    Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

    JAXBElement<Car> root =
        unmarshaller.unmarshal(new StreamSource(new StringReader(xml)), Car.class);
    Car car = root.getValue();

    LOGGER.info("unmarshalled {} from root element <{}>", car, root.getName());
    return car;
  }
```

```java
  @Test
  void unmarshal() throws JAXBException {
    Car car = carXmlMapper.unmarshal(GOLF_XML);

    assertThat(car.getId()).isEqualTo("DEF-456");
    assertThat(car.getMake()).isEqualTo("Golf");
    assertThat(car.getManufacturer()).isEqualTo("Volkswagen");
  }
```

With the class as argument, JAXB doesn't check the name of the root element at all: it maps the content of any root element to a `Car`. Even a truck:

```java
  @Test
  void unmarshalAcceptsAnyRootElementName() throws JAXBException {
    Car car = carXmlMapper.unmarshal("<truck id=\"GHI-789\"><make>Actros</make></truck>");

    assertThat(car.getMake()).isEqualTo("Actros");
  }
```

> [!TIP]
> If the name of the root element matters to you, check `root.getName()` before you return `root.getValue()`.

## Running the Tests

Run the tests with the Maven wrapper:

```shell
./mvnw test
```

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.codenotfound.jaxb.CarXmlMapperTest
18:43:57.034 INFO  [main] com.codenotfound.jaxb.CarXmlMapper - unmarshalled Car[id=DEF-456, make=Golf, manufacturer=Volkswagen] from root element <car>
18:43:57.104 INFO  [main] com.codenotfound.jaxb.CarXmlMapper - unmarshalled Car[id=GHI-789, make=Actros, manufacturer=null] from root element <truck>
18:43:57.115 INFO  [main] com.codenotfound.jaxb.CarXmlMapper - marshalled Car[id=ABC-123, make=Passat, manufacturer=Volkswagen] to XML:
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<car id="ABC-123">
    <make>Passat</make>
    <manufacturer>Volkswagen</manufacturer>
</car>
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.349 s -- in com.codenotfound.jaxb.CarXmlMapperTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
```

The test methods run in an order that JUnit picks. The log line with `<truck>` shows that JAXB made a `Car` from a truck: only the name of the root element gives it away.

In this tutorial you learned why JAXB needs a root element, how to marshal an object without `@XmlRootElement` by wrapping it in a `JAXBElement`, and how to unmarshal it by passing the class to the `unmarshal()` method.

This is the last tutorial for now: go back to the [JAXB tutorials page](../README.md) for an overview.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jaxb/issues).
