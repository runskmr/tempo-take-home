import kotlin.test.Test
import kotlin.test.assertEquals

class HierarchyTest {
    @Test
    fun `filters the supplied example`() {
        val hierarchy = hierarchyOf(
            nodeIds = intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11),
            depths = intArrayOf(0, 1, 2, 3, 1, 0, 1, 0, 1, 1, 2),
        )

        val result = hierarchy.filter { nodeId -> nodeId % 3 != 0 }

        assertHierarchyEquals(
            expectedNodeIds = intArrayOf(1, 2, 5, 8, 10, 11),
            expectedDepths = intArrayOf(0, 1, 1, 0, 1, 2),
            actual = result,
        )
    }

    @Test
    fun `returns an empty hierarchy when input is empty`() {
        val result = hierarchyOf(intArrayOf(), intArrayOf()).filter { true }

        assertHierarchyEquals(intArrayOf(), intArrayOf(), result)
    }

    @Test
    fun `keeps every node when every node passes`() {
        val nodeIds = intArrayOf(1, 2, 3, 4, 5)
        val depths = intArrayOf(0, 1, 2, 0, 1)

        val result = hierarchyOf(nodeIds, depths).filter { true }

        assertHierarchyEquals(nodeIds, depths, result)
    }

    @Test
    fun `removes every node when every node fails`() {
        val result = hierarchyOf(
            nodeIds = intArrayOf(1, 2, 3, 4),
            depths = intArrayOf(0, 1, 0, 1),
        ).filter { false }

        assertHierarchyEquals(intArrayOf(), intArrayOf(), result)
    }

    @Test
    fun `rejecting a root removes its descendants but not the next tree`() {
        val result = hierarchyOf(
            nodeIds = intArrayOf(1, 2, 3, 4, 5),
            depths = intArrayOf(0, 1, 2, 0, 1),
        ).filter { nodeId -> nodeId != 1 }

        assertHierarchyEquals(
            expectedNodeIds = intArrayOf(4, 5),
            expectedDepths = intArrayOf(0, 1),
            actual = result,
        )
    }

    @Test
    fun `rejecting an intermediate node removes its subtree and keeps its sibling`() {
        val result = hierarchyOf(
            nodeIds = intArrayOf(1, 2, 3, 4, 5, 6),
            depths = intArrayOf(0, 1, 2, 3, 1, 2),
        ).filter { nodeId -> nodeId != 2 }

        assertHierarchyEquals(
            expectedNodeIds = intArrayOf(1, 5, 6),
            expectedDepths = intArrayOf(0, 1, 2),
            actual = result,
        )
    }

    @Test
    fun `preserves DFS order and original depths across multiple trees`() {
        val result = hierarchyOf(
            nodeIds = intArrayOf(10, 11, 12, 20, 21, 30),
            depths = intArrayOf(0, 1, 1, 0, 1, 0),
        ).filter { nodeId -> nodeId != 11 && nodeId != 20 }

        assertHierarchyEquals(
            expectedNodeIds = intArrayOf(10, 12, 30),
            expectedDepths = intArrayOf(0, 1, 0),
            actual = result,
        )
    }

    @Test
    fun `handles a deep hierarchy without recursion`() {
        val size = 10_000
        val nodeIds = IntArray(size) { it }
        val depths = IntArray(size) { it }

        val result = hierarchyOf(nodeIds, depths).filter { true }

        assertEquals(size, result.size)
        assertEquals(size - 1, result.nodeId(size - 1))
        assertEquals(size - 1, result.depth(size - 1))
    }

    private fun hierarchyOf(nodeIds: IntArray, depths: IntArray): Hierarchy =
        ArrayBasedHierarchy(nodeIds, depths)

    private fun assertHierarchyEquals(
        expectedNodeIds: IntArray,
        expectedDepths: IntArray,
        actual: Hierarchy,
    ) {
        assertEquals(expectedNodeIds.size, actual.size, "Unexpected hierarchy size")
        expectedNodeIds.indices.forEach { index ->
            assertEquals(expectedNodeIds[index], actual.nodeId(index), "Unexpected node ID at index $index")
            assertEquals(expectedDepths[index], actual.depth(index), "Unexpected depth at index $index")
        }
    }
}
