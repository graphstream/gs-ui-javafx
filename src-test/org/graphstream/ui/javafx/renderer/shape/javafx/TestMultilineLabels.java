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
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;

/**
 * Labels containing "\n" are drawn on several lines. The last line stays where a
 * single line label is drawn and the previous lines are stacked above it.
 */
public class TestMultilineLabels {

	private static final double EPS = 1e-9;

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

	private IconAndText labelFor(String label) {
		GraphicGraph graph = new GraphicGraph("g");
		graph.setAttribute("ui.stylesheet", "node { text-size: 14px; }");
		GraphicNode node = (GraphicNode) graph.addNode("A");
		IconAndText iat = IconAndText.apply(node.getStyle(), new DefaultCamera2D(graph), node);
		iat.setText(null, label);
		return iat;
	}

	private FxTextBox boxFor(String label) {
		return (FxTextBox) labelFor(label).text;
	}

	/** Text node with the font of the labels used in these tests. */
	private Text text(String s) {
		Text t = new Text(s);
		t.setFont(boxFor("X").font);
		t.setBoundsType(TextBoundsType.LOGICAL);
		return t;
	}

	private static double ascent(Text t) {
		return -t.getBoundsInLocal().getMinY();
	}

	private static double descent(Text t) {
		return t.getBoundsInLocal().getMaxY();
	}

	@Test
	public void testSingleLineIsUnchanged() {
		FxTextBox box = boxFor("Hello");
		Text ref = text("Hello");
		assertEquals(1, box.getLineCount());
		assertEquals(ascent(ref), box.getAscent(), EPS);
		assertEquals(descent(ref), box.getDescent(), EPS);
		assertEquals(ref.getBoundsInLocal().getWidth(), box.getWidth(), EPS);
		assertEquals(ref.getBoundsInLocal().getHeight(), box.getHeight(), EPS);
	}

	@Test
	public void testTwoLines() {
		FxTextBox box = boxFor("A\nA much wider line");
		Text a = text("A");

		assertEquals("A\nA much wider line", box.getText());
		assertEquals(2, box.getLineCount());
		assertEquals(ascent(a) + box.lineHeight, box.getAscent(), EPS);
		assertEquals(descent(a), box.getDescent(), EPS);
		assertEquals(text("A much wider line").getBoundsInLocal().getWidth(), box.getWidth(), EPS);
	}

	/** Lines are drawn with the label font, they must be spaced accordingly. */
	@Test
	public void testLineHeightFollowsTextSize() {
		GraphicGraph graph = new GraphicGraph("g");
		graph.setAttribute("ui.stylesheet", "node { text-size: 40px; }");
		GraphicNode node = (GraphicNode) graph.addNode("A");
		IconAndText iat = IconAndText.apply(node.getStyle(), new DefaultCamera2D(graph), node);
		iat.setText(null, "A\nB");
		FxTextBox box = (FxTextBox) iat.text;
		assertTrue(box.lineHeight >= 40);
		assertTrue(box.lineHeight >= box.text.getBoundsInLocal().getHeight());
	}

	@Test
	public void testLabelHeightGrowsByOneLinePerLine() {
		double lh = boxFor("A\nB\nC").lineHeight;
		assertEquals(2 * lh, labelFor("A\nB\nC").getHeight() - labelFor("A").getHeight(), EPS);
	}

	@Test
	public void testEmptyLinesAreKept() {
		FxTextBox box = boxFor("A\n\nB");
		assertEquals(3, box.getLineCount());
		assertEquals(ascent(box.text) + 2 * box.lineHeight, box.getAscent(), EPS);
	}

	@Test
	public void testWindowsLineBreaksAndTrailingBreak() {
		assertEquals(2, boxFor("A\r\nB").getLineCount());
		assertEquals(1, boxFor("A\n").getLineCount());
	}

	@Test
	public void testOnlyLineBreaks() throws Exception {
		FxTextBox box = boxFor("\n\n");
		assertNull(box.text);
		assertEquals(0, box.getWidth(), EPS);
		assertEquals(0, box.getAscent(), EPS);
		render("\n\n"); // must not throw
	}

	/** The last line is drawn where the single line was, the first one above it. */
	@Test
	public void testRendering() throws Exception {
		Rectangle2D one = render("X");
		Rectangle2D two = render("X\nX");
		double lh = boxFor("X").lineHeight;

		assertEquals(one.getMinX(), two.getMinX(), EPS);
		assertEquals(one.getWidth(), two.getWidth(), EPS);
		assertEquals(one.getMaxY(), two.getMaxY(), EPS);
		assertEquals(one.getMinY() - lh, two.getMinY(), 1.0);
	}

	/** Renders the label on a canvas and returns the bounds of the drawn pixels. */
	private Rectangle2D render(String label) throws Exception {
		FxTextBox box = boxFor(label);
		FutureTask<Rectangle2D> task = new FutureTask<>(() -> {
			Canvas canvas = new Canvas(200, 200);
			GraphicsContext g = canvas.getGraphicsContext2D();
			g.setFill(Color.WHITE);
			g.fillRect(0, 0, 200, 200);
			BackendJ2D backend = new BackendJ2D();
			backend.prepareNewFrame(g);
			box.render(backend, 50, 150);
			WritableImage img = canvas.snapshot(null, null);
			return inkBounds(img);
		});
		Platform.runLater(task);
		return task.get(10, TimeUnit.SECONDS);
	}

	private static Rectangle2D inkBounds(WritableImage img) {
		PixelReader px = img.getPixelReader();
		int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
		for (int y = 0; y < (int) img.getHeight(); y++)
			for (int x = 0; x < (int) img.getWidth(); x++)
				if ((px.getArgb(x, y) & 0xFFFFFF) != 0xFFFFFF) {
					minX = Math.min(minX, x);
					minY = Math.min(minY, y);
					maxX = Math.max(maxX, x);
					maxY = Math.max(maxY, y);
				}
		if (maxX < 0)
			return Rectangle2D.EMPTY;
		return new Rectangle2D(minX, minY, maxX - minX + 1, maxY - minY + 1);
	}
}
