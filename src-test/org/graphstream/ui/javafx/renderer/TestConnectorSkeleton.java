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
package org.graphstream.ui.javafx.renderer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * The skeleton of an edge is kept between frames, so a change of the
 * "ui.points" attribute must replace the previous points.
 */
public class TestConnectorSkeleton {

	@Test
	public void testUiPointsUpdate() {
		ConnectorSkeleton skel = new ConnectorSkeleton();

		skel.setPoly(new Object[] { 0.0, 0.0, 0.0, 3.0, 4.0, 0.0 });
		assertTrue(skel.isPoly());
		assertEquals(5, skel.length(), 1e-9);

		// Same skeleton, new value of "ui.points" (as on the next frame).
		skel.setPoly(new Object[] { 0.0, 0.0, 0.0, 6.0, 8.0, 0.0, 6.0, 9.0, 0.0 });
		assertEquals(3, skel.size());
		assertEquals(6, skel.apply(1).x, 1e-9);
		assertEquals(8, skel.apply(1).y, 1e-9);
		assertEquals(11, skel.length(), 1e-9);
	}

	@Test
	public void testSamePointsKeepCachedLengths() {
		ConnectorSkeleton skel = new ConnectorSkeleton();
		Object[] points = { 0.0, 0.0, 0.0, 3.0, 4.0, 0.0 };

		skel.setPoly(points);
		double[] lengths = skel.segmentsLengths();
		skel.setPoly(points);
		assertTrue(lengths == skel.segmentsLengths());
	}
}
