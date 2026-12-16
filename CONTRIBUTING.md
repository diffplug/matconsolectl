# Contributing to MatConsoleCtl

Please target pull requests at `main`.

## Build instructions

Run Gradle with JDK 21 and install JDK 11 alongside it. Gradle uses the JDK 11
toolchain to compile against the Java 6 APIs for older MATLAB releases.
Run `./gradlew javaToolchains` to check detection. If necessary, pass
`-Porg.gradle.java.installations.paths=/path/to/jdk11` to Gradle.

Run `./gradlew build` for the jars, formatting checks and non-MATLAB tests.
Use `./gradlew spotlessApply` to fix formatting.

## Maven Central releases

Run `./gradlew changelogPrint -Prelease=true` to check the next version.
To inspect the unsigned release without uploading it, run
`./gradlew check assemble -Prelease=true`. The check verifies the generated POM coordinates.
Check `build/libs/` and `build/publications/mavenJava/pom-default.xml` for
`com.diffplug.matsim:matconsolectl`. Version 4.6.1 used the artifact
name `matlabcontrol`. Its OSGi bundle name remains unchanged.

For initial setup, restrict pushes to the `release` branch to maintainers and
allow the `maven-central` GitHub environment to deploy only from that branch.
Store the Central Portal token pair as `NEXUS_USER` and `NEXUS_PASS`, the
ASCII-armored signing subkey as `GPG_KEY`, and its passphrase as `GPG_PASSPHRASE`.
Use the original values without additional Base64 encoding. The signing subkey
must match the ID in `.github/workflows/deploy.yml`.

1. Fast-forward `release` to the reviewed commit on `main`.
2. Run the **deploy** workflow on `release`. It waits for Central to confirm
   publication before committing the changelog, pushing the tag and creating
   the GitHub release.
3. Merge the changelog commit back into `main`. If the workflow stops after
   upload, check Central before retrying. A published version is immutable.

## Testing MATLAB stuff

In order to keep CI happy, there are three kinds of tests:

* `gradlew test` doesn't need MATLAB, automatically called by `gradlew build`
* `gradlew testMatlabHeadless` needs MATLAB but not a human, see [GetAndSetTest.java](test/matlabcontrol/GetAndSetTest.java?ts=4)
* `gradlew testMatlabInteractive` needs MATLAB and a human, see [CopyPasteTest.java](test/matlabcontrol/CopyPasteTest.java?ts=4)
* `gradlew testMatlabAll` runs all of the above

## License

By contributing your code, you agree to license your contribution under the terms of the New BSD license as such:

```
All code up to tags/original:
Copyright (c) 2013, Joshua Kaplan
All rights reserved.

Redistribution and use in source and binary forms, with or without modification, are permitted provided that the
following conditions are met:
- Redistributions of source code must retain the above copyright notice, this list of conditions and the following
disclaimer.
- Redistributions in binary form must reproduce the above copyright notice, this list of conditions and the
following disclaimer in the documentation and/or other materials provided with the distribution.
- Neither the name of matlabcontrol nor the names of its contributors may be used to endorse or promote products
derived from this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES,
INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.


All code after tags/original:
Copyright (c) 2015, DiffPlug
All rights reserved.

Redistribution and use in source and binary forms, with or without modification, are permitted provided that the
following conditions are met:
- Redistributions of source code must retain the above copyright notice, this list of conditions and the following
disclaimer.
- Redistributions in binary form must reproduce the above copyright notice, this list of conditions and the
following disclaimer in the documentation and/or other materials provided with the distribution.
- Neither the name of MatConsoleCtl nor the names of its contributors may be used to endorse or promote products
derived from this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES,
INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY,
WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
```
