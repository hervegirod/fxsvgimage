# fxsvgimage
This library allows to convert a SVG file to a JavaFX Node tree or an Image. See https://fxsvgimage.sourceforge.io/ for a more
complete documentation.

Note that contrary to other existing libraries, this library has no external dependencies (including Batik)

## Using fxsvgimage as a maven/gradle dependency

fxsvgimage is not yet available in maven central. Until it is you can still use a release as a maven or gradle dependency
through [![Release](https://jitpack.io/v/hervegirod/fxsvgimage.svg)](https://jitpack.io/#hervegirod/fxsvgimage)

For maven do the following:
1. Add jitpack to your list of repositories i.e. in the `<repositories>` section add:
```xml
    <repository>
      <id>jitpack.io</id>
      <url>https://jitpack.io</url>
    </repository>
```
2. add the latest release of fxsvgimage just as you would add a normal dependency e.g:

**Core only** (SVG loading/conversion, no CSS stylesheet support):
```xml
    <dependency>
      <groupId>com.github.hervegirod</groupId>
      <artifactId>fxsvgimage</artifactId>
      <version>1.9.2</version>
    </dependency>
```

**Core + CSS parser** (adds CSS stylesheet handling):
```xml
    <dependency>
      <groupId>com.github.hervegirod</groupId>
      <artifactId>fxsvgimage</artifactId>
      <version>1.9.2</version>
    </dependency>
    <dependency>
      <groupId>com.github.hervegirod</groupId>
      <artifactId>fxsvgimage</artifactId>
      <version>1.9.2</version>
      <classifier>cssparser</classifier>
    </dependency>
```

For gradle it would be:
```groovy
repositories {
  mavenCentral()
  maven { url 'https://jitpack.io' }
}
dependencies {
  // Core only
  implementation 'com.github.hervegirod:fxsvgimage:1.9.2'

  // Add this for CSS stylesheet support
  implementation 'com.github.hervegirod:fxsvgimage:1.9.2:cssparser'
}
```
See https://jitpack.io/ for info on the syntax for other build systems such as sbt, leiningen etc.

# History
See [HISTORY.md](HISTORY.md)

# Building with Maven

Run `mvn clean install -DskipTests` to build and install the library, including the CSS parser,
sources and Javadoc jars. Use either a Java 8 JDK that includes JavaFX or JDK 11 or later.
On JDK 11+, Maven automatically supplies OpenJFX for compilation and testing. This also allows
JitPack to build with JDK 17, selected in `jitpack.yml`. The Java 8 source and bytecode targets
are unchanged. JDK 9 and 10 are not supported build environments.

OpenJFX dependencies have `provided` scope: applications still supply their own JavaFX runtime,
and JavaFX is neither bundled in the library jars nor added as a transitive runtime dependency.
The build defaults to OpenJFX 17.0.21, which supports JDK 11+ and selects native libraries for
both x86_64 and ARM64 on macOS and Linux. Use `-Djavafx.version=<version>` to select another
version compatible with your build JDK and platform. If your JDK already supplies JavaFX,
`-Dskip.openjfx` disables the profile. The Maven Central artifacts for OpenJFX 17.0.21 do not
include Windows ARM64 native libraries. For native JavaFX execution on Windows ARM64, use a JDK
that bundles JavaFX, such as Liberica Full 11, and build with `-Dskip.openjfx`.
With a JDK that does not bundle JavaFX, add `-Djavafx.platform=win` to compile on Windows ARM64, for example
`mvn install -DskipTests -Djavafx.platform=win`. This selects x64 JavaFX classes for compilation;
the x64 native libraries cannot run JavaFX tests on a native ARM64 JDK.
Tests that initialize JavaFX require a graphical environment.

`mvn verify` checks compiled code against the Java 8 API using Animal Sniffer. Only JavaFX is
excluded from that signature check. CI runs the full test suite on Java 8 with bundled JavaFX
and on JDK 11, 17 and 25. It then reruns that suite against the packaged jars on Java 8,
without recompilation. A Linux ARM64 job also runs the full suite with the default native dependencies.

This fix requires a new release tag (or a branch/commit dependency) on JitPack; it does not
change artifacts for the existing `1.9.2` tag.

# Usage
This tools allows to allows to convert a SVG file to a JavaFX Node tree or an Image. Just calls one of the static `load` methods, for example:
~~~~
SVGImage img = SVGLoader.load(<my SVG file>);
~~~~
The `SVGImage` class is a `Group`.

It also allows to convert a JavaFX Node tree to a SVG file. For example:
~~~~
      ConverterParameters params = new ConverterParameters();
      params.width = 150;
      params.height = 150;
      SVGConverter converter = new SVGConverter();
      converter.convert(<my JavaFX root>, params, <my SVG file>);
~~~~

# Supported SVG constructs
This library support:
- clip paths
- linear gradients
- radial gradients
- filters
- rect, circle, ellipse, path, polygon, polyline, line, image, text, tspan
- use, symbol
- fill, stroke, style, class, transform attributes
- animations (partial)

# Limitations
- Radial gradients which use absolute values for their definitions do not work correctly for the moment

# Other libraries
The following libraries also convert a SVG file to a JavaFX Node tree:
- https://github.com/afester/FranzXaver converts a SVG file but uses Batik internally
- https://github.com/codecentric/javafxsvg converts a SVG file but uses Batik internally
