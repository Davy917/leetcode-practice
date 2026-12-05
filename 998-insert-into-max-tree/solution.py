from typing import Optional
class TreeNode:
    def __init__(self, val, left, right) -> None:
        self.val = val
        self.left = left
        self.right = right    
class Solution:
    def insertIntoMaxTree(self, root: Optional[TreeNode], val: int) -> Optional[TreeNode]:
        if root is None:
            return TreeNode(val, None, None)
        if val > root.val:
            return TreeNode(val, root, None)
        root.right = self.insertIntoMaxTree(root.right, val)
        return root
"""
自己寫的java
抄答案python, go

教學影片
https://www.youtube.com/watch?v=mKxSzz9opWg

扣友提供解答:
https://leetcode.cn/problems/maximum-binary-tree-ii/solutions/1785544/by-ac_oier-v82s/

insertIntoMaxTree(root=5, val=3)
└─ 3 <= 5, 遞迴到右子樹
   insertIntoMaxTree(root=4, val=3)
   └─ 3 <= 4, 遞迴到右子樹
      insertIntoMaxTree(root=null, val=3)
      └─ root == null => return new TreeNode(3)
   └─ 回傳後: 4.right = 3, return 4
└─ 回傳後: 5.right = 4, return 5
"""