# <img align="left" src="matconsolectl.png"> MatConsoleCtl: Control MATLAB from Java

[![Maven Central](https://img.shields.io/maven-central/v/com.diffplug.matsim/matconsolectl)](https://central.sonatype.com/artifact/com.diffplug.matsim/matconsolectl)
[![GitHub release](https://img.shields.io/github/v/release/diffplug/matconsolectl?display_name=release)](https://github.com/diffplug/matconsolectl/releases/latest)
[![CI](https://github.com/diffplug/matconsolectl/actions/workflows/gradle-build.yml/badge.svg?branch=main)](https://github.com/diffplug/matconsolectl/actions/workflows/gradle-build.yml)
[![BSD license](https://img.shields.io/badge/license-BSD-blue.svg)](LICENSE)

MatConsoleCtl lets Java applications start MATLAB or connect to an existing session, run commands and functions, and read and write workspace variables.

## Install

Add the [4.6.2 release](https://github.com/diffplug/matconsolectl/releases/tag/release/4.6.2) from Maven Central to your Gradle build.

```gradle
dependencies {
    implementation("com.diffplug.matsim:matconsolectl:4.6.2")
}
```

**Upgrading from 4.6.1?** Change the artifact ID from `matlabcontrol` back to `matconsolectl`. Keep your `matlabcontrol.*` Java imports. If you use 4.6.0, only the version changes. See [#31](https://github.com/diffplug/matconsolectl/issues/31) and the [changelog](CHANGES.md).

## Example

```java
// Reuse a previously controlled session if available, or start MATLAB.
MatlabProxyFactoryOptions options = new MatlabProxyFactoryOptions.Builder()
        .setUsePreviouslyControlledSession(true)
        .build();
MatlabProxyFactory factory = new MatlabProxyFactory(options);
MatlabProxy proxy = factory.getProxy();
try {
    proxy.eval("disp('hello world!')");
    proxy.setVariable("a", new double[]{5.0});
    double[] a = (double[]) proxy.getVariable("a");
    System.out.println(a[0]);
} finally {
    proxy.disconnect();
}
```

[Download the 4.6.2 Javadoc archive](https://repo.maven.apache.org/maven2/com/diffplug/matsim/matconsolectl/4.6.2/matconsolectl-4.6.2-javadoc.jar) for the complete API, including `MatlabProxyFactoryOptions.Builder` and `MatlabProxy`.

Contributions are welcome, see the [contributing guide](CONTRIBUTING.md) for development info.

## Demo

Use Java 8 for the bundled demo GUI. To run it inside MATLAB with Java 8, use this script.

```matlab
version = '4.6.2';
tempdir = 'matconsolectl_demo';

% make a directory to copy the jar into
mkdir(tempdir);
% download the jar
URL = ['https://repo.maven.apache.org/maven2/com/diffplug/matsim/matconsolectl/' version '/matconsolectl-' version '.jar'];
filename = [tempdir '/matconsolectl-' version '.jar'];
websave(filename,URL);
% add it to the path
javaaddpath(fullfile(pwd, filename));

% run it
matlabcontrol.demo.DemoMain
```

You can also run the demo outside of MATLAB by downloading the [4.6.2 JAR](https://repo.maven.apache.org/maven2/com/diffplug/matsim/matconsolectl/4.6.2/matconsolectl-4.6.2.jar), then running `java -jar matconsolectl-4.6.2.jar` at a console.

## Compatibility

MatConsoleCtl targets Java 6 bytecode and runs on Windows, macOS, and Linux. Earlier releases supported MATLAB R2007b through R2016b.

**If MATLAB runs on Java 9 or later**, MatConsoleCtl must be on MATLAB's *static* Java class path. The system class
loader can no longer be extended at runtime, so this has to be in place before MATLAB starts. It matters from MATLAB
R2026b, which ships no JRE of its own and runs on whichever OpenJDK is installed.

When MatConsoleCtl launches MATLAB for you, ask it to configure that itself:

```java
MatlabProxyFactoryOptions options = new MatlabProxyFactoryOptions.Builder()
		.setConfigureStaticClassPath(true)
		.build();
```

MATLAB then starts with default preferences rather than yours, which is why it is off by default. Passing your own
`MATLAB_PREFDIR` to `setMatlabEnvironment` takes precedence.

To do the same by hand (on 4.6.2, which reports the situation but leaves the remedy to you, or to keep control
of the preference directory), write the absolute path of the MatConsoleCtl JAR into a `javaclasspath.txt` of
your own and point the MATLAB you are launching at the directory holding it:

```java
Map<String, String> environment = new HashMap<String, String>();
environment.put("MATLAB_PREFDIR", preferenceDirectory.getAbsolutePath());

MatlabProxyFactoryOptions options = new MatlabProxyFactoryOptions.Builder()
		.setMatlabEnvironment(environment)
		.build();
```

MATLAB reads `javaclasspath.txt` from that directory as it starts, so the entry has to be absolute and has to exist;
MATLAB ignores entries that are neither, without reporting it.

When you connect to a session of MATLAB that is already running, MatConsoleCtl cannot do this for you: add the
absolute path of the MatConsoleCtl JAR to `javaclasspath.txt` in MATLAB's preferences folder (`prefdir`) and restart
MATLAB before connecting. See
[MATLAB's Java class path documentation](https://www.mathworks.com/help/matlab/ref/javaclasspath.html).

## Acknowledgements

This is forked from the matlabcontrol project originally maintained on the now-defunct [Google Code](https://code.google.com/p/matlabcontrol/).  The name was changed to ensure that we don't infringe the original project's license, but we did not change the package names, so this project is binary compatible with the original matlabcontrol.  We are very thankful to Joshua Kaplan for creating matlabcontrol, but this fork is in no way associated with or endorsed by any authors of the original project.

We have fixed some bugs and added some features (see the [changelog](CHANGES.md)), and we will maintain this library into the future.  We're happy to accept [pull requests](CONTRIBUTING.md) too!

* Formatted by [spotless](https://github.com/diffplug/spotless), [as such](https://github.com/diffplug/matconsolectl/blob/v4.4.1/build.gradle?ts=4#L169-L189).
* Bugs found by [findbugs](http://findbugs.sourceforge.net/), [as such](https://github.com/diffplug/matconsolectl/blob/v4.4.1/build.gradle?ts=4#L191-L215).
* OSGi metadata generated by JRuyi's [osgibnd-gradle-plugin] (https://github.com/jruyi/osgibnd-gradle-plugin), which leverages Peter Kriens' [bnd](http://www.aqute.biz/Bnd/Bnd).
* Scripts in the `.ci` folder are inspired by [Ben Limmer's work](http://benlimmer.com/2013/12/26/automatically-publish-javadoc-to-gh-pages-with-travis-ci/).
* Built by [gradle](http://gradle.org/).
* Tested by [junit](http://junit.org/).
* Maintained by [DiffPlug](http://www.diffplug.com/).
