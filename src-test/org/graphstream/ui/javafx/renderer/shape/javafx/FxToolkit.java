/*
 * This file is part of GraphStream <http://graphstream-project.org>.
 * 
 * GraphStream is a library whose purpose is to handle static or dynamic
 * graph, create them from scratch, file or any source and display them.
 * 
 * This program is free software distributed under the terms of two licenses, the
 * CeCILL-C license that fits European law, and the GNU Lesser General Public
 * License. You can  use, modify and/ or redistribute the software under the terms
 * of the CeCILL-C license as circulated by CEA, CNRS and INRIA at the following
 * URL <http://www.cecill.info> or under the terms of the GNU LGPL as published by
 * the Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 * 
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 * PARTICULAR PURPOSE.  See the GNU Lesser General Public License for more details.
 * 
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * 
 * The fact that you are presently reading this means that you have had
 * knowledge of the CeCILL-C and LGPL licenses and that you accept their terms.
 */
package org.graphstream.ui.javafx.renderer.shape.javafx;

import org.junit.Assume;

import javafx.application.Platform;
import javafx.scene.text.Font;

/**
 * Tests that need the JavaFX toolkit (fonts, canvas) call {@link #assumeStarted()}
 * first: they are skipped when the toolkit cannot run, e.g. without a display.
 * When the environment variable {@code GS_REQUIRE_JAVAFX} is {@code true} (on
 * the CI, which provides a virtual display) they fail instead, so that they
 * cannot be skipped silently.
 */
public final class FxToolkit {

	private static Throwable failure;
	private static boolean tried;

	private FxToolkit() {
	}

	public static synchronized void assumeStarted() {
		if (!tried) {
			tried = true;
			try {
				Platform.startup(() -> {
				});
			} catch (IllegalStateException alreadyStarted) {
				// Started elsewhere, checked below.
			} catch (Throwable t) {
				failure = t;
			}
			if (failure == null) {
				try {
					Font.getDefault();
				} catch (Throwable t) {
					failure = t;
				}
			}
			if (failure != null) {
				System.err.println("JavaFX toolkit unavailable, tests needing it are skipped:");
				failure.printStackTrace();
			}
		}
		if (failure != null && "true".equals(System.getenv("GS_REQUIRE_JAVAFX")))
			throw new AssertionError("JavaFX toolkit required (GS_REQUIRE_JAVAFX=true) but unavailable", failure);
		Assume.assumeNoException("JavaFX toolkit unavailable (no display?)", failure);
	}
}
