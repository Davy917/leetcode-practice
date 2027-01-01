#自己寫的, 挑戰1hr成功
class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right
class Solution:
    def removeLeafNodes(self, root: TreeNode | None, target: int) -> TreeNode | None:
        def dfs(node) -> bool:
            if node.left and node.right:
                if dfs(node.left) and node.left.val == target:
                    node.left = None
                if dfs(node.right) and node.right.val == target:
                    node.right = None
            elif node.left:
                if dfs(node.left) and node.left.val == target:
                    node.left = None
            elif node.right:
                if dfs(node.right) and node.right.val == target:
                    node.right = None
            else:
                return True
            return False if node.left or node.right else True

        dfs(root)
        if root.val == target and not root.left and not root.right:
            return None
        return root
#待優化