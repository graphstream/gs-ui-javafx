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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.graphicGraph.GraphicNode;
import org.graphstream.ui.view.camera.DefaultCamera2D;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Setting the text of a label box several times.
 */
public class TestTextBoxSetText {

	/** Fonts can only be created once the JavaFX toolkit is running. */
	@BeforeClass
	public static void startToolkit() {
		FxToolkit.assumeStarted();
	}

	private FxTextBox box() {
		GraphicGraph graph = new GraphicGraph("g");
		GraphicNode node = (GraphicNode) graph.addNode("A");
		return (FxTextBox) IconAndText.apply(node.getStyle(), new DefaultCamera2D(graph), node).text;
	}

	/** Setting the same string again used to erase the label. */
	@Test
	public void testSameTextTwiceKeepsIt() {
		FxTextBox box = box();
		String label = "Hello";
		box.setText(label, null);
		double width = box.getWidth();
		box.setText(label, null);
		assertEquals("Hello", box.getText());
		assertTrue(width > 0);
		assertEquals(width, box.getWidth(), 1e-9);
		assertTrue(box.getAscent() > 0);
	}

	@Test
	public void testEqualTextTwiceKeepsIt() {
		FxTextBox box = box();
		box.setText("Hello", null);
		box.setText(new String("Hello"), null);
		assertEquals("Hello", box.getText());
		assertTrue(box.getWidth() > 0);
	}

	@Test
	public void testChangeText() {
		FxTextBox box = box();
		box.setText("A", null);
		double narrow = box.getWidth();
		box.setText("A much wider label", null);
		assertEquals("A much wider label", box.getText());
		assertTrue(box.getWidth() > narrow);
	}

	/** Removing the label (null or empty text) clears the box. */
	@Test
	public void testClearText() {
		FxTextBox box = box();
		box.setText("Hello", null);
		box.setText(null, null);
		assertNull(box.getText());
		assertEquals(0, box.getWidth(), 1e-9);
		assertEquals(0, box.getAscent(), 1e-9);
		assertEquals(0, box.getDescent(), 1e-9);

		box.setText("Hello", null);
		box.setText("", null);
		assertNull(box.getText());
		assertEquals(0, box.getWidth(), 1e-9);

		box.setText("Back", null);
		assertEquals("Back", box.getText());
		assertTrue(box.getWidth() > 0);
	}
}
