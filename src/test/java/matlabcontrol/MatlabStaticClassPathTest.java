/*
 * Code licensed under new-style BSD (see LICENSE).
 * All code up to tags/original: Copyright (c) 2013, Joshua Kaplan
 * All code after tags/original: Copyright (c) 2016, DiffPlug
 */
package matlabcontrol;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/**
 * Tests the preference directory that puts matlabcontrol on MATLAB's static Java class path.
 * <br><br>
 * MATLAB silently ignores entries in {@code javaclasspath.txt} that are relative or do not exist, so what the file
 * contains is asserted rather than only that it was written.
 */
public class MatlabStaticClassPathTest {
	@Test
	public void writesJavaClassPathFileWhereMatlabReadsIt() throws MatlabConnectionException {
		File preferenceDirectory = MatlabStaticClassPath.createPreferenceDirectory("/some/where/matlabcontrol.jar");

		assertTrue("MATLAB reads javaclasspath.txt from the directory MATLAB_PREFDIR points at",
				new File(preferenceDirectory, "javaclasspath.txt").isFile());
	}

	@Test
	public void listsExactlyTheGivenLocation() throws Exception {
		String codeLocation = new File("some-place/matlabcontrol.jar").getAbsolutePath();

		File preferenceDirectory = MatlabStaticClassPath.createPreferenceDirectory(codeLocation);

		List<String> entries = readLines(new File(preferenceDirectory, "javaclasspath.txt"));
		assertEquals("every extra entry would silently widen MATLAB's class path", 1, entries.size());
		assertEquals(codeLocation, entries.get(0));
	}

	/**
	 * The location matlabcontrol would really be launched with has to be usable, otherwise MATLAB ignores it and the
	 * connection fails with the error this configuration exists to prevent.
	 */
	@Test
	public void theRealSupportCodeLocationIsAbsoluteAndExists() throws Exception {
		String codeLocation = Configuration.getSupportCodeLocation();

		File preferenceDirectory = MatlabStaticClassPath.createPreferenceDirectory(codeLocation);

		List<String> entries = readLines(new File(preferenceDirectory, "javaclasspath.txt"));
		File entry = new File(entries.get(0));
		assertTrue("MATLAB ignores relative entries: " + entry, entry.isAbsolute());
		assertTrue("MATLAB ignores entries that do not exist: " + entry, entry.exists());
	}

	/**
	 * Two launched sessions must not be handed the same directory: MATLAB writes its own preferences and caches into
	 * it, so sharing would make one session's state leak into another.
	 */
	@Test
	public void eachCallGetsItsOwnDirectory() throws MatlabConnectionException {
		File first = MatlabStaticClassPath.createPreferenceDirectory("/some/where/matlabcontrol.jar");
		File second = MatlabStaticClassPath.createPreferenceDirectory("/some/where/matlabcontrol.jar");

		assertFalse("each launched session needs its own preference directory", first.equals(second));
	}

	private static List<String> readLines(File file) throws IOException {
		List<String> lines = new ArrayList<String>();
		BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), Charset.forName("UTF-8")));
		try {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.length() > 0) {
					lines.add(line);
				}
			}
		} finally {
			reader.close();
		}

		return lines;
	}
}
