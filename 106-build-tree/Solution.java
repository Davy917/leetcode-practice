import Tree.TreeNode;
import java.util.HashMap;
class Solution106 {
    int n;
    int[] postorder;
    HashMap<Integer, Integer> map;
    public TreeNode buildTree(int[] inorder, int[] postorder) {
        this.postorder = postorder;
        this.n = inorder.length;
        this.map = new HashMap<>();
        for (int i = 0; i < n; i++)
            map.put(inorder[i], i);
        return dfs(0, n-1);
    }
    public TreeNode dfs(int l, int r){
        if (l > r) return null;
        var node = new TreeNode(postorder[--n]);
        int m = map.get(node.getVal());
        node.setRight(dfs(m+1, r));
        node.setLeft(dfs(l, m-1));
        return node;
    }
}
/*
自己寫的:
思路參照 105-build-tree/solution.py
 */