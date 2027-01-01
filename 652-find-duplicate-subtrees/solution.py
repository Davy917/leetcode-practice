#自己寫的
from collections import defaultdict
class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right
class Solution:
    def findDuplicateSubtrees(self, root: TreeNode | None) -> list[TreeNode | None]:
        def dfs(node) -> str:
            if not node:
                return ""
            tree = f"{node.val}({dfs(node.left)})({dfs(node.right)})"
            count[tree] += 1
            if count[tree] == 2:
                ans.append(node)
            return tree
        count = defaultdict(int)
        ans = []
        dfs(root)
        return ans