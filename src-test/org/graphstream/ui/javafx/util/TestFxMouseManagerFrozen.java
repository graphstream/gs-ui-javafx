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

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.ui.fx_viewer.FxDefaultView;
import org.graphstream.ui.fx_viewer.FxViewer;
import org.graphstream.ui.fx_viewer.util.FxMouseManager;
import org.graphstream.ui.graphicGraph.GraphicElement;
import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.javafx.renderer.shape.javafx.FxToolkit;
import org.graphstream.ui.view.Viewer;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Dragging a node freezes it for the layout during the drag; releasing it must
 * not unfreeze a node that the user had frozen (gs-core#79).
 */
public class TestFxMouseManagerFrozen {

	@BeforeClass
	public static void startToolkit() {
		FxToolkit.assumeStarted();
	}

	/** Gives access to the press and release callbacks. */
	static class Manager extends FxMouseManager {
		void press(GraphicElement e, MouseEvent ev) {
			mouseButtonPressOnElement(e, ev);
		}

		void release(GraphicElement e, MouseEvent ev) {
			mouseButtonReleaseOffElement(e, ev);
		}
	}

	private static <T> T onFx(Callable<T> c) throws Exception {
		FutureTask<T> task = new FutureTask<>(c);
		Platform.runLater(task);
		return task.get(10, TimeUnit.SECONDS);
	}

	private static MouseEvent event(javafx.event.EventType<MouseEvent> type) {
		return new MouseEvent(type, 10, 10, 10, 10, MouseButton.PRIMARY, 1, false, false, false, false, true,
				false, false, false, false, true, null);
	}

	/** Press and release the given node, checking it is frozen in between. */
	private static boolean[] drag(String... ids) throws Exception {
		return onFx(() -> {
			Graph g = new SingleGraph("g");
			g.addNode("free").setAttribute("xy", 0, 0);
			g.addNode("frozen").setAttribute("xy", 1, 1);
			g.getNode("frozen").setAttribute("layout.frozen");

			FxViewer viewer = new FxViewer(g, Viewer.ThreadingModel.GRAPH_IN_GUI_THREAD);
			FxDefaultView view = (FxDefaultView) viewer.addDefaultView(false);
			GraphicGraph gg = viewer.getGraphicGraph();
			Manager manager = new Manager();
			manager.init(gg, view);

			for (String id : ids) {
				GraphicElement e = (GraphicElement) gg.getNode(id);
				manager.press(e, event(MouseEvent.MOUSE_PRESSED));
				assertTrue("frozen during the drag", e.hasAttribute("layout.frozen"));
				manager.release(e, event(MouseEvent.MOUSE_RELEASED));
			}

			boolean[] frozen = { gg.getNode("free").hasAttribute("layout.frozen"),
					gg.getNode("frozen").hasAttribute("layout.frozen") };
			// Not closed: closing a viewer whose view was never shown fails
			// (NullPointerException in the renderer), see gs-core#150.
			return frozen;
		});
	}

	@Test(timeout = 30000)
	public void testFrozenNodeStaysFrozen() throws Exception {
		assertTrue(drag("frozen")[1]);
	}

	@Test(timeout = 30000)
	public void testFreeNodeIsReleased() throws Exception {
		assertFalse(drag("free")[0]);
	}

	/** A free node dragged after a frozen one is still released. */
	@Test(timeout = 30000)
	public void testFrozenThenFree() throws Exception {
		boolean[] frozen = drag("frozen", "free");
		assertFalse(frozen[0]);
		assertTrue(frozen[1]);
	}
}
