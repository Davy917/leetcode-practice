#自己寫的
from typing import Optional
class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right
class Solution:
    def findTilt(self, root: Optional[TreeNode]) -> int:
        def dfs(node) -> int:
            nonlocal slope
            if not node:
                return 0
            l = dfs(node.left)
            r = dfs(node.right)
            slope += abs(l - r)
            return node.val + l + r
        slope = 0
        dfs(root)
        return slope