/*
官方解答go
自己寫的java, python
 */
import java.util.HashMap;
import Tree.TreeNode;

class Solution105{
    public TreeNode buildTree(int[] preorder, int[] inorder) {
        var map = new HashMap<Integer, Integer>();
        for (int i = 0; i < inorder.length; i++)
            map.put(inorder[i], i);

        var root = new TreeNode(preorder[0]);
        for (int i = 1; i < preorder.length; i++) {
            TreeNode cur = root, node = new TreeNode(preorder[i]);
            while (cur != null) {
                if (map.get(node.getVal()) < map.get(cur.getVal())){
                    if (cur.getLeft() == null){
                        cur.setLeft(node);
                        break;
                    }
                    cur = cur.getLeft();
                } else {
                    if (cur.getRight() == null){
                        cur.setRight(node);
                        break;
                    }
                    cur = cur.getRight();
                }
            }
        }
        return root;
    }
}
/*
自己寫的
思路:
先拆解問題, 為什麼要給preorder, inorder, 只給其中一個無法解題嗎?
人類思維, 只給其中一個就能畫樹狀圖了?
錯, 還是要preorder + inorder才能確定

假設
preorder = [3,20,15,8,6,7,9]
inorder = [8,15,6,20,7,3,9]

preorder 前序遍歷 -> 中左右
可以確定 root.val = preorder[0] = 3
無法確定 root.left, root.right

inorder 中序遍歷 -> 左中右
n = inorder.length
inorder[5] = 3
inorder[8, ..., 3, ...n-1]
        左子樹     右子樹

有辦法直接確認 root.left, root.right ?
無法, 只能確定
root.left = inorder[8, ..., 3)  其中一個
root.right = inorder[3..., n]   其中一個

先看回preorder -> 中左右
root        必定preorder[0]
root.left   必定preorder[1] --->錯
root.right  還無法確定

root.left繼續延伸
preorder = [3,20,15,8,6,7,9]
inorder = [8,15,6,20,7,3,9]

先猜root.left.val = 20
root.val = inorder[5] = 3
20 在inorder[5]左邊 or 右邊?
    左邊, root.left.val = 20

    root.val = inorder[3] = 20
    15 在inorder[3]左邊 or 右邊?
        左邊, root.left.val = 15

            root.val = inorder[1] = 15
            8 在inorder[1]左邊 or 右邊?
                左邊, root.left.val = 8

                root.val = inorder[0] = 8
                6 在inorder[0]左邊 or 右邊?
                   右邊, root.right.val = 6 <--發現謬誤, 8.right.val = 6, 實際上應該是15.right.val = 6

再看另一組測資:
preorder = [3,9,8,20,15,7]
inorder = [9,8,3,15,20,7]

先猜root.left.val = 9
root.val = inorder[2] = 3
9 在inorder[2]左邊 or 右邊?
    左邊, root.left.val = 9

    root.val = inorder[0] = 9
    8 在inorder[0]左邊 or 右邊?
        右邊, root.right.val = 8 <---9.right.val = 8, 這邊是正確的

        root.val = inorder[1] = 8
        20 在inorder[1]左邊 or 右邊?
        右邊, root.right.val = 20 <---8.right.val = 20, 這邊又錯了
沒有辦法把新節點插入到正確位置, 這個判斷式有問題--->20 在inorder[1]左邊 or 右邊?

繼續以上面這個為例:
應該改成inorder中 20的下標在3右邊, 所以3.right.val = 20

再看回第一組側資的謬誤 8.right.val = 6
inorder中6的下標 < 3下標
inorder中6的下標 < 20下標
inorder中6的下標 > 15下標, 到這邊就終止了
node.right.val = 6, 也就是15.right.val = 6

關鍵:
一個新節點要加入, 必須從頭不斷找潛在父節點, 也就是跟路徑上所有可能的元素做比較

聯想到什麼?
字典 <數值: 該數值在inorder的下標>

假設:
preorder = [3,20,15,8,6,7,9]
inorder = [8,15,6,20,7,3,9]
map = {{8: 0}, {15: 1}, {6: 2}, {20: 3}, {7: 4}, {3: 5}, {9: 6}}


思路轉代碼的環節:
root = preorder[0] <---最一開始的發現, 也是preorder很重要的用途
index = 1, 遍歷preorder
潛在父節點(cur) = root
創建newNode
    不斷幫 newNode 找位置
    map.get(新節點值) < map.get(潛在父節點)
        潛在父節點.left 有節點?
            有 -> 往左走
            沒有 -> 潛在父節點.left = 新節點值
    map.get(新節點值) > map.get(潛在父節點)
        潛在父節點.right 有節點?
            有 -> 往右走
            沒有 -> 潛在父節點.right = 新節點值

時間複雜度O(n平方), 有機會進化到O(n)
務必畫樹狀圖, 進行推演以及理解

接著看python版本優化至時間複雜度O(n)
*/