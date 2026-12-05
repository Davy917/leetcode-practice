import Tree.TreeNode;
class Solution998 {
    TreeNode newNode;
    public TreeNode insertIntoMaxTree(TreeNode root, int val) {
        newNode = new TreeNode(val);
        if (val > root.getVal()){
            newNode.setLeft(root);
            return newNode;
        }
        dfs(root);
        return root;
    }
    void dfs(TreeNode node){
        if (node.getRight() == null){
            node.setRight(newNode);
            return;
        }
        if (node.getRight().getVal() < newNode.getVal()){
            var temp = node.getRight();
            node.setRight(newNode);
            newNode.setLeft(temp);
            return;
        }
        dfs(node.getRight());
    }
}
/*
自己寫的:
思路:
val的大小是關鍵
root > val 的情況下, 有沒有可能跑到root左邊?
不可能, 也就是這題只需要往root的右邊找

遍歷root.right這棵樹, 找到val該被安插在哪

舉例:
a = [1,5,2,3], root = 5
b = [1,5,2,3,4], root = 5, val = 4
4 > 5 -> N
node.right.val = 3
4 > 3 -> Y
node.right = 4
node.right.left = 3

這題在考察題目的理解力, 理解後把意圖轉化成代碼
*/