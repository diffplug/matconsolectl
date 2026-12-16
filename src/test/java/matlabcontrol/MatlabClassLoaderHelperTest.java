/*
 * Code licensed under new-style BSD (see LICENSE).
 * All code up to tags/original: Copyright (c) 2013, Joshua Kaplan
 * All code after tags/original: Copyright (c) 2016, DiffPlug
 */
package matlabcontrol;

import static org.junit.Assert.assertSame;

import org.junit.Test;

/**
 * Tests that class loading can be configured on any Java version.
 * <br><br>
 * matlabcontrol registers its own {@code java.rmi.server.RMIClassLoaderSpi}, which the RMI runtime resolves through
 * the system class loader, so matlabcontrol has to be reachable from that loader. While these tests run it is, because
 * the test class path is loaded by it - the same situation as MATLAB having matlabcontrol on its static class path.
 * <br><br>
 * Up to Java 8 {@link MatlabClassLoaderHelper} determined this by casting the system class loader to a
 * {@link java.net.URLClassLoader}. From Java 9 the application class loader is no longer one, so the cast threw a
 * {@link ClassCastException}. That aborted the statement sequence MATLAB is launched with, leaving the connection to
 * time out with nothing printed to explain why.
 */
public class MatlabClassLoaderHelperTest {
	/**
	 * Establishes the precondition the test below relies on. If this fails the other test proves nothing, because
	 * matlabcontrol would legitimately not be reachable from the system class loader.
	 */
	@Test
	public void isReachableFromSystemClassLoader() throws ClassNotFoundException {
		ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();

		assertSame("matlabcontrol is expected to be loaded by the system class loader while testing",
				MatlabClassLoaderHelper.class,
				systemClassLoader.loadClass(MatlabClassLoaderHelper.class.getName()));
	}

	/**
	 * Fails with a {@link ClassCastException} on Java 9 and later without the accompanying fix.
	 */
	@Test
	public void configureClassLoadingSucceeds() throws MatlabConnectionException {
		MatlabClassLoaderHelper.configureClassLoading();
	}
}
