#自己寫的
from typing import Optional
class TreeNode:
    def __init__(self, val = 0, left = None, right = None):
        self.val = val
        self.left = left
        self.right = right

class Codec:
    def serialize(self, root: Optional[TreeNode]) -> str:
        def dfs(node) -> None:
            if node.left and node.right:
                arr.append(str(node.val))
                arr.append("(")
                dfs(node.left)
                arr.append(")(")
                dfs(node.right)
                arr.append(")")
            elif node.right:
                arr.append(str(node.val))
                arr.append("(")
                dfs(node.right)
                arr.append(")")
            elif node.left:
                arr.append(str(node.val))
                arr.append("(")
                dfs(node.left)
                arr.append(")")
            else:
                arr.append(str(node.val))
        if not root:
            return ""
        arr: list[str] = []
        dfs(root)
        return ''.join(arr)

    def deserialize(self, data: str) -> Optional[TreeNode]:
        if not data:
            return None
        i = 0
        def dfs(parent: TreeNode):
            nonlocal i
            while i < len(data) and data[i] == "(":
                i += 1
                child = TreeNode(consume())
                if child.val > parent.val:
                    parent.right = dfs(child)
                else:
                    parent.left = dfs(child)
            i += 1
            return parent

        def consume() -> int:
            val = 0
            nonlocal i
            while(i < len(data) and data[i] not in {'(', ')'}):
                val = val * 10 + (ord(data[i]) - 48)
                i += 1
            return val
        return dfs(TreeNode(consume()))