#第二次練習, 自己寫的
class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right
class Solution:
    def maxPathSum(self, root: TreeNode | None) -> int:
        ans = -1001
        def dfs(node) -> int:
            nonlocal ans
            if not node:
                return 0
            l = dfs(node.left)
            r = dfs(node.right)
            if l > 0 and r > 0:
                ans = max(ans, node.val + l + r)
                return node.val + l if l > r else node.val + r
            elif l > 0:
                ans = max(ans, node.val + l)
                return node.val + l
            elif r > 0:
                ans = max(ans, node.val + r)
                return node.val + r
            else:
                ans = max(ans, node.val)
                return node.val
        dfs(root)
        return ans
