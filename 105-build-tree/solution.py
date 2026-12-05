from typing import List
from typing import Optional
class TreeNode:
    def __init__(self, val, left, right) -> None:
        self.val = val
        self.left = left
        self.right = right
class Solution:
    def buildTree(self, preorder: List[int], inorder: List[int]) -> Optional[TreeNode]:
        map = {}
        for i, v in enumerate(inorder):
            map[v] = i
        print(map)
        return self.myBuildTree(preorder, 0, len(preorder)-1, map, 0, len(inorder)-1)
    def myBuildTree(self, preorder, preLeft, preRight, map, inLeft, inRight):
        if preLeft > preRight or inLeft > inRight:
            return None
        rootVal = preorder[preLeft]
        root = TreeNode(rootVal, None, None)
        pIndex = map[rootVal]
        root.left = self.myBuildTree(preorder, preLeft + 1, pIndex - inLeft + preLeft, map, inLeft, pIndex - 1)
        root.right = self.myBuildTree(preorder, pIndex - inLeft + preLeft + 1, preRight, map, pIndex + 1, inRight)
        return root

if __name__ == "__main__":
    preorder = [3, 9, 20, 15, 7]
    inorder = [9, 3, 15, 20, 7]
    Solution().buildTree(preorder, inorder)
"""

自己寫的java
官方解答python ,go

FAQ:
左子樹的右邊界 pIndex - inLeft + preLeft 怎麼來的 ?

假設 x 為 preorder 左子樹的右邊界
x - (preLeft + 1) = pIndex - 1 - inLeft
x = pIndex - inLeft + preLeft

preorder:
[preLeft][preLeft + 1, pIndex - inLeft + preLeft] [pIndex - inLeft + preLeft + 1, preRight]

inorder:
[inLeft, pIndex - 1][pIndex][pIndex + 1, inRight]

官方視頻題解:
04:30開始看
https://leetcode.cn/problems/construct-binary-tree-from-preorder-and-inorder-traversal/solutions/255811/cong-qian-xu-yu-zhong-xu-bian-li-xu-lie-gou-zao-9/

[遞迴樹]
buildTree(cur=[3,9,20,15,7], preL=0, preR=4, inL=0, inR=4)
│
├─ root = 3 (preorder[0])
│  pIndex = 1 (inorder中3的位置)
│
├─ 左子树: buildTree(cur, 1, 1, inL=0, inR=0)
│  │
│  ├─ root = 9 (preorder[1])
│  │  pIndex = 0
│  │
│  ├─ 左子树: buildTree(cur, 2, 1, ...) → null (preL > preR)
│  │
│  └─ 右子树: buildTree(cur, 2, 1, ...) → null (preL > preR)
│  │
│  └─ return TreeNode(9)
│
└─ 右子树: buildTree(cur, 2, 4, inL=2, inR=4)
   │
   ├─ root = 20 (preorder[2])
   │  pIndex = 3
   │
   ├─ 左子树: buildTree(cur, 3, 3, inL=2, inR=2)
   │  │
   │  ├─ root = 15 (preorder[3])
   │  │  pIndex = 2
   │  │
   │  ├─ 左: null | 右: null
   │  │
   │  └─ return TreeNode(15)
   │
   └─ 右子树: buildTree(cur, 4, 4, inL=4, inR=4)
      │
      ├─ root = 7 (preorder[4])
      │  pIndex = 4
      │
      ├─ 左: null | 右: null
      │
      └─ return TreeNode(7)
   │
   └─ return TreeNode(20, left=15, right=7)

└─ return TreeNode(3, left=9, right=20)
"""