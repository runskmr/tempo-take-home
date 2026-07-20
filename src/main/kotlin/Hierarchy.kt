interface Hierarchy {
    val size: Int

    fun nodeId(index: Int): Int

    fun depth(index: Int): Int

    fun formatString(): String = (0 until size).joinToString(
        separator = ", ",
        prefix = "[",
        postfix = "]",
    ) { index -> "${nodeId(index)}:${depth(index)}" }
}

fun Hierarchy.filter(nodeIdPredicate: (Int) -> Boolean): Hierarchy {
    if (size == 0) {
        return ArrayBasedHierarchy(IntArray(0), IntArray(0))
    }

    val filteredNodeIds = IntArray(size)
    val filteredDepths = IntArray(size)
    // In DFS order, the previous result at depth - 1 belongs to the parent.
    val parentPassed = BooleanArray(size)
    var filteredSize = 0

    for (index in 0 until size) {
        val nodeDepth = depth(index)
        val ancestorsPassed = nodeDepth == 0 || parentPassed[nodeDepth - 1]
        val keepNode = ancestorsPassed && nodeIdPredicate(nodeId(index))
        parentPassed[nodeDepth] = keepNode

        if (keepNode) {
            filteredNodeIds[filteredSize] = nodeId(index)
            filteredDepths[filteredSize] = nodeDepth
            filteredSize++
        }
    }

    return ArrayBasedHierarchy(
        filteredNodeIds.copyOf(filteredSize),
        filteredDepths.copyOf(filteredSize),
    )
}

class ArrayBasedHierarchy(
    private val myNodeIds: IntArray,
    private val myDepths: IntArray,
) : Hierarchy {
    init {
        require(myNodeIds.size == myDepths.size) {
            "Node ID and depth arrays must have the same size"
        }
    }

    override val size: Int = myDepths.size

    override fun nodeId(index: Int): Int = myNodeIds[index]

    override fun depth(index: Int): Int = myDepths[index]
}
