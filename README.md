# HtmlCompressor

[![Java CI](https://github.com/hazendaz/htmlcompressor/actions/workflows/ci.yaml/badge.svg)](https://github.com/hazendaz/htmlcompressor/actions/workflows/ci.yaml)
[![Coverage Status](https://coveralls.io/repos/github/hazendaz/htmlcompressor/badge.svg?branch=master)](https://coveralls.io/github/hazendaz/htmlcompressor?branch=master)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.hazendaz/htmlcompressor.svg)](https://central.sonatype.com/artifact/com.github.hazendaz/htmlcompressor)
[![Apache 2](https://img.shields.io/badge/license-Apache%202-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)

![hazendaz](src/site/resources/images/hazendaz-banner.jpg)

See the project site [here](https://hazendaz.github.io/htmlcompressor/).

Small, fast and easy-to-use Java library that minifies HTML or XML source by removing extra whitespace, comments, and other unnecessary characters
without breaking the content structure. As a result, pages become smaller in size and load faster.

## Version Selection

- HtmlCompressor 1.x supports the javax namespace.
- HtmlCompressor 2.x supports the jakarta namespace.

## Installation

HtmlCompressor is distributed through [Maven Central](https://central.sonatype.com/artifact/com.github.hazendaz/htmlcompressor).

Add the following dependency to your Maven project:

```xml
<dependency>
    <groupId>com.github.hazendaz</groupId>
    <artifactId>htmlcompressor</artifactId>
    <version>RELEASE_VERSION</version>
</dependency>
```

For Gradle projects, add the dependency:

```groovy
implementation 'com.github.hazendaz:htmlcompressor:RELEASE_VERSION'
```

HtmlCompressor is a standard Java library and can also be used directly from other Java build systems or applications by resolving its Maven Central dependencies.

## Usage

HtmlCompressor can be integrated directly into Java applications to compress HTML or XML content programmatically.

For Maven projects, [htmlcompressor-maven-plugin](https://github.com/hazendaz/htmlcompressor-maven-plugin) provides integration for compressing HTML and XML resources as part of the build lifecycle.

For other build systems, HtmlCompressor can be called directly from Java code and integrated into existing build processes.

Refer to the [project site](https://hazendaz.github.io/htmlcompressor/) for documentation and usage examples.

## Project Build

- Install JDK 21+ (https://www.oracle.com/java/technologies/downloads/).
- Install Maven 3.9.16+ (https://maven.apache.org/download.html).
- Run `mvn clean install`.
- Compiled binaries will be placed in the `/target` subdirectory.

## Changelog

- Changelog for 1.5.3 and earlier is available [here](CHANGELOG.md).
- Subsequent changes are documented in GitHub releases.
