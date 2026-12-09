import Tree.TreeNode;
class Solution572 {
    public boolean isSubtree(TreeNode root, TreeNode subRoot) {
        if (root == null) return false;
        if (isSametree(root, subRoot)) return true;
        return isSubtree(root.getLeft(), subRoot) || isSubtree(root.getRight(), subRoot);
    }
    public boolean isSametree(TreeNode root, TreeNode subRoot) {
        if (root == null && subRoot == null) return true;
        else if (root == null || subRoot == null) return false;
        else if (root.getVal() != subRoot.getVal()) return false;
        return isSametree(root.getLeft(), subRoot.getLeft()) && isSametree(root.getRight(), subRoot.getRight());
    }
}
//自己寫的, 建議先看過100-is-same-tree\solution.py