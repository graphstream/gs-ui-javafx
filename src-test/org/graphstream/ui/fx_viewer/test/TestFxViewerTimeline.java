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
package org.graphstream.ui.fx_viewer.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.ui.fx_viewer.FxViewer;
import org.graphstream.ui.javafx.renderer.shape.javafx.FxToolkit;
import org.graphstream.ui.view.Viewer.ThreadingModel;
import org.junit.BeforeClass;
import org.junit.Test;

import javafx.animation.Animation;
import javafx.application.Platform;

/**
 * The viewer timer is started on the JavaFX thread (issue #28: it was started
 * from a new thread, which raced with the toolkit: "pulseTimer is null").
 */
public class TestFxViewerTimeline {

	@BeforeClass
	public static void startToolkit() {
		FxToolkit.assumeStarted();
	}

	/** Gives access to the timeline of the viewer. */
	static class Viewer extends FxViewer {
		Viewer(Graph graph) {
			super(graph, ThreadingModel.GRAPH_IN_ANOTHER_THREAD);
		}

		Animation.Status status() throws Exception {
			FutureTask<Animation.Status> s = new FutureTask<>(timeline::getStatus);
			Platform.runLater(s);
			return s.get(5, TimeUnit.SECONDS);
		}
	}

	private static void waitRunning(Viewer v) throws Exception {
		long end = System.currentTimeMillis() + 5000;
		while (v.status() != Animation.Status.RUNNING) {
			assertTrue("timeline not started", System.currentTimeMillis() < end);
			Thread.sleep(20);
		}
	}

	@Test(timeout = 20000)
	public void testTimelineStartsFromAnotherThread() throws Exception {
		Graph g = new SingleGraph("g");
		Viewer v = new Viewer(g);
		try {
			waitRunning(v);
			// The timer pumps the events of the graph into the viewer.
			g.addNode("A");
			long end = System.currentTimeMillis() + 5000;
			while (v.getGraphicGraph().getNode("A") == null) {
				assertTrue("events not pumped", System.currentTimeMillis() < end);
				Thread.sleep(20);
			}
		} finally {
			Platform.runLater(v::close);
		}
	}

	@Test(timeout = 20000)
	public void testTimelineStartsFromTheFxThread() throws Exception {
		FutureTask<Viewer> create = new FutureTask<>(() -> new Viewer(new SingleGraph("g")));
		Platform.runLater(create);
		Viewer v = create.get(5, TimeUnit.SECONDS);
		try {
			waitRunning(v);
			assertEquals(Animation.Status.RUNNING, v.status());
		} finally {
			Platform.runLater(v::close);
		}
	}

	/**
	 * The situation of the issue: a viewer created before the JavaFX toolkit is
	 * started, in a fresh JVM. The timer must start and pump the graph events.
	 */
	@Test(timeout = 60000)
	public void testViewerCreatedBeforeTheToolkit() throws Exception {
		String java = System.getProperty("java.home") + "/bin/java";
		ProcessBuilder pb = new ProcessBuilder(java, "-cp", System.getProperty("java.class.path"),
				"-Djavafx.cachedir=" + System.getProperty("javafx.cachedir", System.getProperty("java.io.tmpdir")),
				ColdStart.class.getName());
		pb.redirectErrorStream(true);
		Process p = pb.start();
		String output = new String(p.getInputStream().readAllBytes());
		assertTrue("child JVM did not end", p.waitFor(50, TimeUnit.SECONDS));
		assertEquals("child JVM output:\n" + output, 0, p.exitValue());
	}

	/** Run in a fresh JVM by testViewerCreatedBeforeTheToolkit(). */
	public static class ColdStart {
		public static void main(String[] args) throws Exception {
			Graph g = new SingleGraph("g");
			FxViewer viewer = new FxViewer(g, ThreadingModel.GRAPH_IN_ANOTHER_THREAD);
			g.addNode("A");

			long end = System.currentTimeMillis() + 10000;
			while (viewer.getGraphicGraph().getNode("A") == null) {
				if (System.currentTimeMillis() > end) {
					System.out.println("events never pumped: the viewer timer did not start");
					System.exit(1);
				}
				Thread.sleep(20);
			}
			System.exit(0);
		}
	}
}
