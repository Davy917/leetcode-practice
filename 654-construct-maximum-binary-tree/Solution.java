/*
官方解答python, go
自己寫的java
 */
import Tree.TreeNode;
class Solution654 {
    int[] nums;
    TreeNode constructMaximumBinaryTree(int[] nums) {
        this.nums = nums;
        return dfs(0, nums.length);
    }
    int maxIdx(int l, int r){
        int maxIdx = l;
        for (int cur = l+1; cur < r; cur++)
            if (nums[cur] > nums[maxIdx]) maxIdx = cur;
        return maxIdx;
    }
    TreeNode dfs(int l, int r){
        if (l == r) return null;
        int m = maxIdx(l, r);
        var node = new TreeNode(nums[m]);
        node.setLeft(dfs(l, m));
        node.setRight(dfs(m+1, r));
        return node;
    }
}

/*
自己寫的
定義:
l:左邊界[閉區間]
r:右邊界(開區間)
m:[l,r)區間內, 最大數字的下標

思路:
以m為中軸, 把整個數組不斷拆成[l, m), [m+1, r)
新的m = [l, m)    區間最大數字的下標
新的m = [m+1, r)  區間最大數字的下標
不斷循環

假設:
index = 0,1,2,3,4,5
nums = [3,2,1,6,0,5]
dfs(0,6), m = 3, newNode = 6
拆成左右兩邊
    nums = [3,2,1]
    dfs(0,3), m = 0, newNode = 3
        拆成左右兩邊
            nums = [3]
            dfs(0,0), return null, 3的leftChid = null
            nums = [2,1]
            dfs(1,3), m = 1, newNode = 2
            ...以此類推
    nums = [0,5]
    dfs(4,6), m = 6, newNode = 5
        ...以此類推

務必拿紙筆把遞迴樹推過一遍
*/