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
package org.graphstream.ui.javafx.renderer.shape.javafx.shapePart;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.Field;

import org.graphstream.ui.graphicGraph.GraphicEdge;
import org.graphstream.ui.graphicGraph.GraphicGraph;
import org.graphstream.ui.graphicGraph.GraphicNode;
import org.junit.Before;
import org.junit.Test;

/**
 * "ui.color" on an element using "fill-mode: dyn-plain" can be any Number.
 */
public class TestDynPlainFill {
	private GraphicNode node;
	private GraphicEdge edge;

	@Before
	public void setUp() {
		GraphicGraph graph = new GraphicGraph("g");
		graph.setAttribute("ui.stylesheet", "node { fill-mode: dyn-plain; fill-color: black, white; }"
				+ "edge { fill-mode: dyn-plain; fill-color: black, white; }");
		node = (GraphicNode) graph.addNode("A");
		graph.addNode("B");
		edge = (GraphicEdge) graph.addEdge("AB", "A", "B");
	}

	private double nodeFillPercent(Object color) throws Exception {
		node.setAttribute("ui.color", color);
		Fillable fillable = new Fillable();
		fillable.configureFillableForElement(node.getStyle(), null, node);
		Field field = Fillable.class.getDeclaredField("theFillPercent");
		field.setAccessible(true);
		return field.getDouble(fillable);
	}

	private double edgeFillPercent(Object color) {
		edge.setAttribute("ui.color", color);
		FillableLine fillable = new FillableLine();
		fillable.configureFillableLineForElement(edge.getStyle(), null, edge);
		return fillable.theFillPercent;
	}

	@Test
	public void testFillable() throws Exception {
		assertEquals(0.25, nodeFillPercent(0.25), 1e-6);
		assertEquals(0.5, nodeFillPercent(0.5f), 1e-6);
		assertEquals(1.0, nodeFillPercent(1), 1e-6);
	}

	@Test
	public void testFillableLine() {
		assertEquals(0.25, edgeFillPercent(0.25), 1e-6);
		assertEquals(0.5, edgeFillPercent(0.5f), 1e-6);
		assertEquals(1.0, edgeFillPercent(1), 1e-6);
	}
}
