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

import static org.junit.Assert.assertEquals;

import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.graphicGraph.GraphicNode;
import org.graphstream.ui.view.camera.DefaultCamera2D;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Test;

import javafx.application.Platform;

/**
 * Offsets and paddings of labels, as described in the CSS reference.
 */
public class TestIconAndText {

	/** Fonts can only be created once the JavaFX toolkit is running. */
	@BeforeClass
	public static void startToolkit() {
		try {
			Platform.startup(() -> {
			});
		} catch (IllegalStateException alreadyStarted) {
			// Started by another test.
		} catch (RuntimeException | UnsatisfiedLinkError noDisplay) {
			Assume.assumeNoException("JavaFX toolkit unavailable (no display?)", noDisplay);
		}
	}

	private IconAndText iconAndTextFor(String style) {
		GraphicGraph graph = new GraphicGraph("g");
		graph.setAttribute("ui.stylesheet", "node { " + style + " }");
		GraphicNode node = (GraphicNode) graph.addNode("A");
		node.setAttribute("ui.label", "A");
		return IconAndText.apply(node.getStyle(), new DefaultCamera2D(graph), node);
	}

	/** "If there is only one value, it is used both for the X and Y axis." */
	@Test
	public void testSingleTextOffsetIsUsedForBothAxes() {
		IconAndText iat = iconAndTextFor("text-offset: 5px; padding: 3px;");
		assertEquals(5, iat.offx, 1e-9);
		assertEquals(5, iat.offy, 1e-9);
	}

	/** The Y offset must not depend on the number of padding values. */
	@Test
	public void testTextOffsetYWithSinglePadding() {
		IconAndText iat = iconAndTextFor("text-offset: 5px, 7px; padding: 3px;");
		assertEquals(5, iat.offx, 1e-9);
		assertEquals(7, iat.offy, 1e-9);
	}

	@Test
	public void testTextPaddingY() {
		IconAndText iat = iconAndTextFor("text-padding: 2px, 6px;");
		FxTextBox box = (FxTextBox) iat.text;
		assertEquals(2, box.padx, 1e-9);
		assertEquals(6, box.pady, 1e-9);
	}
}
