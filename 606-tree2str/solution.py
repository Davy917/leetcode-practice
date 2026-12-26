#自己寫的
class TreeNode:
    def __init__(self, val = 0, left = None, right = None) -> None:
        self.val = val
        self.left = left
        self.right = right

from typing import Optional
class Solution:
    def tree2str(self, root: Optional[TreeNode]) -> str:
        def dfs(node):
            if not node:
                return ""
            elif not node.left and not node.right:
                return str(node.val)
            return str(node.val) + "(" + dfs(node.left) + ")" + "(" + dfs(node.right) + ")"
        return dfs(root).replace(")()", ")")