# HtmlCompressor

[![Java CI](https://github.com/hazendaz/htmlcompressor/actions/workflows/ci.yaml/badge.svg)](https://github.com/hazendaz/htmlcompressor/actions/workflows/ci.yaml)
[![Coverage Status](https://coveralls.io/repos/github/hazendaz/htmlcompressor/badge.svg?branch=master)](https://coveralls.io/github/hazendaz/htmlcompressor?branch=master)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.hazendaz/htmlcompressor.svg)](https://central.sonatype.com/artifact/com.github.hazendaz/htmlcompressor)
[![Apache 2](https://img.shields.io/badge/license-Apache%202-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)

![hazendaz](src/site/resources/images/hazendaz-banner.jpg)

See the project site [here](https://hazendaz.github.io/htmlcompressor/).

Small, fast and very easy to use Java library that minifies given HTML or XML source by removing extra whitespaces, comments and other unneeded characters without breaking the content structure. As a result pages become smaller in size and load faster. A command-line version of the compressor is also available.

## Version Selection

- HtmlCompressor 1.x supports the javax namespace.
- HtmlCompressor 2.x supports the jakarta namespace.

## Distribution Contents

The distribution ZIP contains:

- `${project.artifactId}-${project.version}.jar` - Main library and executable command-line application.
- `lib/` - Runtime dependencies, including optional compression engines and their transitive dependencies.
- `README.md` - This documentation.

The distribution is intended for standalone command-line use and Java projects that do not use Maven.

## Usage

### Java Projects

For Java projects, add the HtmlCompressor JAR and the JARs in the `lib/` directory to your project's classpath.

Maven users can instead declare the dependency directly:

```xml
<dependency>
    <groupId>com.github.hazendaz</groupId>
    <artifactId>htmlcompressor</artifactId>
    <version>${project.version}</version>
</dependency>
```

### Command Line

The distribution includes all runtime dependencies required by the command-line application.

Run the following command from the extracted distribution directory:

```shell
java -jar ${project.artifactId}-${project.version}.jar -h
```

This displays a brief description of the available parameters.

Refer to the [project site](https://hazendaz.github.io/htmlcompressor/) for documentation.

## Project Build

- Install JDK 21+ (https://www.oracle.com/java/technologies/downloads/).
- Install Maven 3.9.16+ (https://maven.apache.org/download.html).
- Run `build.bat` or `build.sh`.
- Compiled binaries will be placed in the `/target` subdirectory.

## Changelog

- Changelog for 1.5.3 and earlier is available [here](CHANGELOG.md).
- Subsequent changes are documented in GitHub releases.
