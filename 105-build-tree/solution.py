"""
官方解答go
自己寫的java, python
"""
from typing import List
from typing import Optional
class TreeNode:
    def __init__(self, val = 0, left = None, right = None) -> None:
        self.val = val
        self.left = left
        self.right = right
class Solution:
    def __init__(self) -> None:
        self.j = 0
    def buildTree(self, preorder: List[int], inorder: List[int]) -> Optional[TreeNode]:
        def dfs(l, r):
            if l > r: return None
            node = TreeNode(preorder[self.j])
            m = d[node.val]
            self.j += 1
            node.left = dfs(l, m - 1)
            node.right = dfs(m + 1, r)
            return node
        d = {v: i for i, v in enumerate(inorder)}
        return dfs(0, len(preorder) - 1)

"""
測資:
preorder = [3,9,8,20,15,7]
inorder = [9,8,3,15,20,7]

挑戰時間複雜度O(n)
每次newNode都從root由上至下找位置 (x)

想到什麼?
遞歸, dfs(左邊界, 右邊界)

看inorder, 試著把每層的l, r列出來
(這步很重要, 即便一開始寫錯也應該列出來)

root.val = 3
root.left 可能在inorder[0 ~ 1]
root.right可能在inorder[3 ~ 5]
左子樹:
    第二層root.val = 9
    root.left 可能在inorder[0 ~ -1]
    root.right可能在inorder[1 ~ 1]
    第二層root.val = 8
    root.left 可能在inorder[1 ~ 0]
    root.right可能在inorder[2 ~ 1]
發現:
如果inorder[l ~ r]當中, l > r
則該層dfs代表:
末尾節點.left = None
末尾節點.right = None
應該直接return

勾勒出dfs的架構:
dfs(l, r)
    if(l > r) return None
    .....
接著把右子樹也逐步列出來, 這邊省略

代碼架構:
dfs(l, r)
    if(l > r) return None
    建newNode
    m = 這個newNode在inorder的index
    把m當成分界線
    newNode.left 只可能在 inorder[l ~ m - 1]
    newNode.right 只可能在 inorder[m + 1 ~ r]
    newNode返回給上一層
"""