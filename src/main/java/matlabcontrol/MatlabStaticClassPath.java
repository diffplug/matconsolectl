/*
 * Code licensed under new-style BSD (see LICENSE).
 * All code up to tags/original: Copyright (c) 2013, Joshua Kaplan
 * All code after tags/original: Copyright (c) 2016, DiffPlug
 */
package matlabcontrol;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Puts matlabcontrol on MATLAB's <em>static</em> Java class path.
 * <p>
 * matlabcontrol registers its own {@code java.rmi.server.RMIClassLoaderSpi}, which the RMI runtime resolves through
 * the system class loader, so matlabcontrol has to be visible to that loader. Up to Java 8 {@link
 * MatlabClassLoaderHelper} achieved this from inside MATLAB by reflectively calling {@code addURL} on the application
 * class loader. From Java 9 the application class loader is no longer a {@code URLClassLoader} and cannot be extended
 * at runtime, so the only remaining way is MATLAB's static class path, which has to be in place before MATLAB starts.
 * <p>
 * MATLAB reads {@code javaclasspath.txt} from its preference directory, and the preference directory can be chosen
 * with the {@code MATLAB_PREFDIR} environment variable. Writing a throwaway preference directory and pointing the
 * MATLAB that is about to be launched at it keeps the preference directory of the machine untouched.
 */
class MatlabStaticClassPath {
	/**
	 * MATLAB reads {@code javaclasspath.txt} as UTF-8. {@code StandardCharsets} is Java 7, this code is Java 6.
	 */
	private static final Charset UTF_8 = Charset.forName("UTF-8");

	/**
	 * Name MATLAB expects for the file listing the static class path entries.
	 */
	private static final String JAVA_CLASS_PATH_FILE = "javaclasspath.txt";

	private static final String PREFERENCE_DIRECTORY_PREFIX = "matlabcontrol-prefdir";

	/**
	 * Preference directories handed to MATLAB, removed when this JVM exits. MATLAB fills them with its own
	 * preferences and caches, which is why {@link File#deleteOnExit()} is not enough: it only removes a directory
	 * that is empty, so every launched session would leave one behind.
	 */
	private static final List<File> TEMPORARY_DIRECTORIES = new CopyOnWriteArrayList<File>();

	static {
		Runtime.getRuntime().addShutdownHook(new Thread("matlabcontrol preference directory cleanup") {
			@Override
			public void run() {
				for (File directory : TEMPORARY_DIRECTORIES) {
					deleteRecursively(directory);
				}
			}
		});
	}

	private MatlabStaticClassPath() {}

	/**
	 * Creates a preference directory that puts {@code codeLocation} on MATLAB's static Java class path.
	 * <p>
	 * The directory is created inside the temporary directory and is removed when this JVM exits, as far as MATLAB
	 * has released it. MATLAB silently
	 * ignores entries that do not exist, so a location that has gone missing produces the same error as no
	 * configuration at all rather than a different one.
	 *
	 * @param codeLocation absolute path of the jar or class directory matlabcontrol is loaded from
	 * @return the directory to point {@code MATLAB_PREFDIR} at
	 * @throws MatlabConnectionException if the directory cannot be created
	 */
	static File createPreferenceDirectory(String codeLocation) throws MatlabConnectionException {
		try {
			File preferenceDirectory = File.createTempFile(PREFERENCE_DIRECTORY_PREFIX, "");

			//createTempFile makes a file, a directory is needed in its place
			if (!preferenceDirectory.delete() || !preferenceDirectory.mkdir()) {
				throw new IOException("Unable to create the preference directory " + preferenceDirectory);
			}
			TEMPORARY_DIRECTORIES.add(preferenceDirectory);

			File classPathFile = new File(preferenceDirectory, JAVA_CLASS_PATH_FILE);
			Writer writer = new OutputStreamWriter(new FileOutputStream(classPathFile), UTF_8);
			try {
				writer.write(codeLocation);
				writer.write(System.getProperty("line.separator"));
			} finally {
				writer.close();
			}

			return preferenceDirectory;
		} catch (IOException e) {
			throw new MatlabConnectionException("Unable to configure MATLAB's static Java class path", e);
		}
	}

	/**
	 * Deletes as much as it can. Anything still held open is left behind rather than delaying the shutdown of the JVM
	 * with retries, since it is in the temporary directory either way.
	 */
	private static void deleteRecursively(File file) {
		File[] children = file.listFiles();
		if (children != null) {
			for (File child : children) {
				deleteRecursively(child);
			}
		}
		file.delete();
	}
}
