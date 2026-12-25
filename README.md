# JAXB Tutorials

[![Build](https://github.com/code-not-found/jaxb/actions/workflows/build.yml/badge.svg)](https://github.com/code-not-found/jaxb/actions/workflows/build.yml)
[![CodeQL](https://github.com/code-not-found/jaxb/actions/workflows/codeql.yml/badge.svg)](https://github.com/code-not-found/jaxb/actions/workflows/codeql.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=code-not-found_jaxb&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=code-not-found_jaxb)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=code-not-found_jaxb&metric=coverage)](https://sonarcloud.io/summary/new_code?id=code-not-found_jaxb)
[![MIT licensed](https://img.shields.io/badge/license-MIT-blue.svg)](./LICENSE)

_These tutorials are also on [codenotfound.com](https://codenotfound.com/topics/jaxb/)._

Hands-on tutorials that show how to convert Java objects to XML and back with [Jakarta XML Binding](https://jakarta.ee/specifications/xml-binding/) (JAXB).

Every tutorial is a **self-contained Maven project** with detailed explanations, working source code and tests that prove it works. The explanation lives in the `README.md` of each folder, right next to the code it describes. Everything is built and tested on every change with **Jakarta XML Binding 4** and **Java 25**. The examples are plain Java: no framework needed.

## What is JAXB?

Jakarta XML Binding maps Java classes to XML. You annotate a class with annotations such as `@XmlRootElement`, `@XmlElement` and `@XmlAttribute`, and a `JAXBContext` then gives you a `Marshaller` that writes an object as XML and an `Unmarshaller` that reads XML into an object.

JAXB used to be part of the JDK as `javax.xml.bind`. Java 11 removed it ([JEP 320](https://openjdk.org/jeps/320)), and since Jakarta XML Binding 3.0 the API lives in the `jakarta.xml.bind` package. Today you add two dependencies: the API (`jakarta.xml.bind:jakarta.xml.bind-api`) and an implementation, usually the [Eclipse Implementation of JAXB](https://eclipse-ee4j.github.io/jaxb-ri/) (`org.glassfish.jaxb:jaxb-runtime`).

## Tutorials

The tutorials are ordered as a learning path. If you are new to JAXB, start at the top.

_Would you like to see another tutorial? [Open an issue](https://github.com/code-not-found/jaxb/issues)._

| Tutorial | What you will learn |
| --- | --- |
| [JAXB Unmarshal XML String Example](jaxb-unmarshal-string/README.md) | Turn an XML `String` into a Java object with an `Unmarshaller` and a `StringReader` |
| [JAXB Missing @XmlRootElement Example](jaxb-missing-rootelement/README.md) | Marshal and unmarshal a class that has no `@XmlRootElement` annotation by wrapping it in a `JAXBElement` |

## Requirements

* A JDK. The tutorials use **Java 25**, a free open source build is available from [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=25). They also run on Java 17 if you change the `java.version` property in the `pom.xml`.
* Nothing else: every project contains the [Maven wrapper](https://maven.apache.org/tools/wrapper/), so you build it with `./mvnw verify` (`mvnw verify` on Windows). Run `./mvnw verify` in the repository root to build all tutorials at once.

## Looking for the old versions?

These tutorials used to target Java 8 and the `javax.xml.bind` API that was part of the JDK. That code is still available under the [`legacy` tag](https://github.com/code-not-found/jaxb/tree/legacy).

## References

* [Jakarta XML Binding 4.0 specification](https://jakarta.ee/specifications/xml-binding/4.0/)
* [Jakarta XML Binding API documentation (Javadoc)](https://jakarta.ee/specifications/xml-binding/4.0/apidocs/jakarta.xml.bind/module-summary.html)
* [Eclipse Implementation of JAXB - User Guide](https://eclipse-ee4j.github.io/jaxb-ri/4.0.10/docs/ch03.html)
* [GitHub - jakartaee/jaxb-api](https://github.com/jakartaee/jaxb-api)
* [Stack Overflow - JAXB Questions](https://stackoverflow.com/questions/tagged/jaxb)
