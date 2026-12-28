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
import static org.junit.Assert.assertTrue;

import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.graphicGraph.GraphicNode;
import org.graphstream.ui.javafx.BackendJ2D;
import org.graphstream.ui.view.camera.DefaultCamera2D;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Test;

import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Label metrics are those of the font used to draw the label, so the label size
 * and its background follow the text-size.
 */
public class TestLabelMetrics {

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

	private FxTextBox boxFor(String style, String label) {
		GraphicGraph graph = new GraphicGraph("g");
		graph.setAttribute("ui.stylesheet", "node { " + style + " }");
		GraphicNode node = (GraphicNode) graph.addNode("A");
		IconAndText iat = IconAndText.apply(node.getStyle(), new DefaultCamera2D(graph), node);
		iat.setText(null, label);
		return (FxTextBox) iat.text;
	}

	@Test
	public void testSizeFollowsTextSize() {
		FxTextBox small = boxFor("text-size: 10px;", "Hello world");
		FxTextBox big = boxFor("text-size: 30px;", "Hello world");
		assertEquals(3, big.getWidth() / small.getWidth(), 0.3);
		assertEquals(3, (big.getAscent() + big.getDescent()) / (small.getAscent() + small.getDescent()), 0.3);
	}

	@Test
	public void testAscentAndDescent() {
		FxTextBox box = boxFor("text-size: 30px;", "Hello");
		assertTrue(box.getAscent() > box.getDescent());
		assertTrue(box.getDescent() > 0);
		assertEquals(box.getHeight(), box.getAscent() + box.getDescent(), 1e-9);
	}

	/** All the text drawn is inside its background box, descenders included. */
	@Test
	public void testBackgroundCoversText() throws Exception {
		FxTextBox box = boxFor("text-size: 30px; text-background-mode: plain; text-background-color: red; text-color: black;",
				"Hello gyp");
		FutureTask<int[][]> task = new FutureTask<>(() -> {
			Canvas canvas = new Canvas(400, 200);
			GraphicsContext g = canvas.getGraphicsContext2D();
			g.setFill(Color.WHITE);
			g.fillRect(0, 0, 400, 200);
			BackendJ2D backend = new BackendJ2D();
			backend.prepareNewFrame(g);
			box.render(backend, 50, 120);
			WritableImage img = canvas.snapshot(null, null);
			PixelReader px = img.getPixelReader();
			// Bounding boxes {minX, minY, maxX, maxY} of the text and of the background.
			int[] text = { Integer.MAX_VALUE, Integer.MAX_VALUE, -1, -1 };
			int[] background = { Integer.MAX_VALUE, Integer.MAX_VALUE, -1, -1 };
			for (int y = 0; y < 200; y++)
				for (int x = 0; x < 400; x++) {
					Color c = px.getColor(x, y);
					if (isRed(c))
						extend(background, x, y);
					else if (c.getRed() < 0.5 && c.getGreen() < 0.5 && c.getBlue() < 0.5)
						extend(text, x, y);
				}
			return new int[][] { text, background };
		});
		Platform.runLater(task);
		int[][] boxes = task.get(10, TimeUnit.SECONDS);
		int[] text = boxes[0], background = boxes[1];

		assertTrue("no text drawn", text[2] >= 0);
		assertTrue("text above the background", text[1] >= background[1]);
		assertTrue("text below the background", text[3] <= background[3]);
		assertTrue("text left of the background", text[0] >= background[0]);
		assertTrue("text right of the background", text[2] <= background[2]);
	}

	private static void extend(int[] b, int x, int y) {
		b[0] = Math.min(b[0], x);
		b[1] = Math.min(b[1], y);
		b[2] = Math.max(b[2], x);
		b[3] = Math.max(b[3], y);
	}

	private static boolean isRed(Color c) {
		return c.getRed() > 0.8 && c.getGreen() < 0.3 && c.getBlue() < 0.3;
	}
}
