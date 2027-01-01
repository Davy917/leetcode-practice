#自己寫的
from collections import defaultdict
class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right
class Solution:
    def findFrequentTreeSum(self, root: TreeNode | None) -> list[int]:
        def dfs(node: TreeNode | None) -> int:
            nonlocal target
            if not node:
                return 0
            n = node.val + dfs(node.left) + dfs(node.right)
            appear[n] += 1
            target = max(target, appear[n])
            return n
        appear = defaultdict(int)
        target = 0
        dfs(root)
        ans = [k for k, v in appear.items() if v == target]
        return ans