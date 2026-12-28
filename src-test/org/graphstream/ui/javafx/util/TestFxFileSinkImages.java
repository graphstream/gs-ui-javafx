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
package org.graphstream.ui.javafx.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.stream.Sink;
import org.graphstream.stream.file.FileSinkImages.OutputType;
import org.graphstream.stream.file.images.Resolutions;
import org.graphstream.ui.javafx.renderer.shape.javafx.FxToolkit;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Images can be produced without calling begin() first (gs-ui-swing issue #18, same code in JavaFX: the image
 * was only created by begin(), writeAll() or a change of resolution).
 */
public class TestFxFileSinkImages {

	@BeforeClass
	public static void startToolkit() {
		FxToolkit.assumeStarted();
	}

	@Rule
	public TemporaryFolder tmp = new TemporaryFolder();

	/** A triangle whose events all go to the given sink. */
	private static Graph triangle(Sink sink) {
		Graph g = new SingleGraph("g");
		if (sink != null)
			g.addSink(sink);
		g.addNode("A").setAttribute("xy", 0, 0);
		g.addNode("B").setAttribute("xy", 1, 0);
		g.addNode("C").setAttribute("xy", 0, 1);
		g.addEdge("AB", "A", "B");
		g.addEdge("BC", "B", "C");
		return g;
	}

	@Test(timeout = 30000)
	public void testOutputNewImageWithoutBegin() throws IOException {
		FxFileSinkImages fsi = new FxFileSinkImages(OutputType.PNG, Resolutions.VGA);
		triangle(fsi);

		File out = new File(tmp.getRoot(), "image.png");
		fsi.outputNewImage(out.getPath());

		BufferedImage img = ImageIO.read(out);
		assertEquals(640, img.getWidth());
		assertEquals(480, img.getHeight());
		assertTrue("the graph is not drawn", drawnPixels(img) > 100);
	}

	/** Opaque, non-white pixels: nodes and edges are drawn in black by default. */
	private static int drawnPixels(BufferedImage img) {
		int count = 0;
		for (int y = 0; y < img.getHeight(); y++)
			for (int x = 0; x < img.getWidth(); x++) {
				int argb = img.getRGB(x, y);
				if ((argb >>> 24) > 128 && (argb & 0xFFFFFF) != 0xFFFFFF)
					count++;
			}
		return count;
	}

	/** An empty graph only clears the image, which was not created either. */
	@Test(timeout = 30000)
	public void testEmptyGraphWithoutBegin() throws IOException {
		FxFileSinkImages fsi = new FxFileSinkImages(OutputType.PNG, Resolutions.QVGA);
		File out = new File(tmp.getRoot(), "empty.png");
		fsi.outputNewImage(out.getPath());
		assertEquals(320, ImageIO.read(out).getWidth());
	}

	@Test(timeout = 30000)
	public void testWriteAllStillWorks() throws IOException {
		FxFileSinkImages fsi = new FxFileSinkImages(OutputType.PNG, Resolutions.QVGA);
		File out = new File(tmp.getRoot(), "all.png");
		fsi.writeAll(triangle(null), out.getPath());
		assertEquals(320, ImageIO.read(out).getWidth());
	}
}
