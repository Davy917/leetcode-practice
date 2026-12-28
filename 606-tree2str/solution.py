#自己寫的
from typing import Optional
class TreeNode:
    def __init__(self, val = 0, left = None, right = None) -> None:
        self.val = val
        self.left = left
        self.right = right
class Solution:
    def tree2str(self, root: Optional[TreeNode]) -> str:
        def dfs(node):
            if node.left and node.right:
                return str(node.val) + "(" + dfs(node.left) + ")(" + dfs(node.right) + ")"
            elif node.right:
                return str(node.val) + "()(" +dfs(node.right) + ")"
            elif node.left:
                return str(node.val) + "(" + dfs(node.left) + ")"
            return str(node.val)
        return dfs(root)