# libquail

LibQuail is a small BUT powerful library for Java teams. It is designed to be easy to use and understand, while still providing a lot of functionality.

## Documentation
The documentation for LibQuail can be found [here](https://azureiangh.github.io/).

## Building (Gradle)
A Gradle build is included.

Basic usage:

```
./gradlew build        # builds jar in build/libs/
./gradlew publishToMavenLocal  # install to local maven cache
```

Generated artifacts:
- libquail-<version>.jar (main classes)
- libquail-<version>-sources.jar
- libquail-<version>-javadoc.jar

To depend on it from another Gradle project after publishing to local maven:

```
dependencies {
    implementation 'com.libquail:libquail:0.1.0'
}
```

### Made on team FRC 3641, The Flying Toasters