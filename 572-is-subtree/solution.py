from typing import Optional
class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right
class Solution:
    def isSubtree(self, root: Optional[TreeNode], subRoot: Optional[TreeNode]) -> bool:
        def isSametree(root, subRoot) -> bool:
            if not root and not subRoot: return True
            elif not root or not subRoot: return False
            elif root.val != subRoot.val: return False
            return isSametree(root.left, subRoot.left) and isSametree(root.right, subRoot.right)
        if not root: return False
        if isSametree(root, subRoot): return True
        return self.isSubtree(root.left, subRoot) or self.isSubtree(root.right, subRoot)

#自己寫的, 建議先看過100-is-same-tree\solution.py