/**
 * Stores an ordered forest as parallel arrays in depth-first traversal order.
 */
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

/**
 * Returns a hierarchy containing a node only when both the node and every one
 * of its ancestors satisfy [nodeIdPredicate].
 *
 * The input is already in depth-first order, so the acceptance state at depth
 * `d - 1` is the current node's parent state. This avoids tree reconstruction
 * and recursion.
 */
fun Hierarchy.filter(nodeIdPredicate: (Int) -> Boolean): Hierarchy {
    if (size == 0) {
        return ArrayBasedHierarchy(IntArray(0), IntArray(0))
    }

    val filteredNodeIds = IntArray(size)
    val filteredDepths = IntArray(size)
    val acceptedAtDepth = BooleanArray(size)
    var filteredSize = 0

    for (index in 0 until size) {
        val nodeDepth = depth(index)
        val ancestorsAccepted = nodeDepth == 0 || acceptedAtDepth[nodeDepth - 1]
        val nodeAccepted = ancestorsAccepted && nodeIdPredicate(nodeId(index))
        acceptedAtDepth[nodeDepth] = nodeAccepted

        if (nodeAccepted) {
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
