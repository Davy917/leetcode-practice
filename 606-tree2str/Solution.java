//自己寫的
import Tree.*;
class Solution606 {
    public String tree2str(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        dfs(root, sb);
        return sb.toString();
    }
    public void dfs(TreeNode node, StringBuilder sb){
        int val = node.getVal();
        if (node.getLeft() != null && node.getRight() != null)
        {
            sb.append(val).append("(");
            dfs(node.getLeft(), sb);
            sb.append(")(");
            dfs(node.getRight(), sb);
            sb.append(")");
        }
        else if (node.getRight() != null)
        {
            sb.append(val).append("()(");
            dfs(node.getRight(), sb);
            sb.append(")");
        }
        else if (node.getLeft() != null)
        {
            sb.append(val).append("(");
            dfs(node.getLeft(), sb);
            sb.append(")");
        } else {
            sb.append(val);
        }
    } 
}