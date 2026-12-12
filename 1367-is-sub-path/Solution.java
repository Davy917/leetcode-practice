import Tree.TreeNode;
import LinkedList.ListNode;

class Solution1367 {
    public boolean isSubPath(ListNode head, TreeNode root) {
        if (root == null) return false;
        if (isSamePath(head, root)) return true;
        return isSubPath(head.next, root.getLeft()) || isSubPath(head.next, root.getRight());
    }
    public boolean isSamePath(ListNode head, TreeNode root) {
        if (head == null && root == null) return true;
        else if (root == null) return false;
        else if (head == null) return true;
        else if (head.val != root.getVal()) return false;
        return isSamePath(head.next, root.getLeft()) || isSamePath(head.next, root.getRight());
    }
}
//自己寫的, 拿這題來改 572-is-subtree/Solution.java