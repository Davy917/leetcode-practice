//官方解答
import java.util.Arrays;
class Solution719 {
    public static int smallestDistancePair(int[] nums, int k) {
        Arrays.sort(nums);
        int n = nums.length;
        int l = 0, r = nums[n-1]-nums[0];
        while (l < r)
        {
            int m = (l + r)/2, cnt = 0;
            for (int j = 0; j < n; j++)
            {
                int i = binarySearch(nums, j, nums[j] - m); //在[0, j]區間, 搜尋nums中 >= nums[j] - m 的第一個下標
                cnt += j-i;
            }
            if (cnt >= k)
                r = m;
            else
                l = m + 1;
        }
        return r;
    }
    public static int binarySearch(int[] nums, int end, int target) {
        int l = 0, r = end;
        while (l < r) {
            int m = (l + r) / 2;
            if (nums[m] < target)
                l = m + 1;
            else
                r = m;
        }
        return r;
    }
    static void main(String[] args) {
        int[] nums = {1,4,4,4,6,9};
        int k = 7;
        System.out.println("Ans = " + smallestDistancePair(nums, k));
    }
}

/*
這題在理解代碼的時候一直覺得很抽象, 直到畫出形象圖, 才能夠理解

smallestDistancePair定義:
l = 0：最小可能距離（有重複數時可以是 0）
r = max(nums) - min(nums)：最大可能距離
m = 距離值域 [0, nums[n-1]-nums[0]] 的中點，它的單位是「距離」
cnt = "假設答案距離是 m" 的前提下，整個陣列中距離 ≤ m 的數對總個數。
j = 枚舉每個數對的右端點
i = binarySearch 回傳的索引：在 [0, j) 中第一個 nums[i] >= target 的位置（找不到就回傳 j）
j - i = 以 nums[j] 為右端點、距離 ≤ m 的數對個數
target = 能和 nums[j] 配對的左端點，其元素值的下限。
為什麼target = nums[j] - m
nums[j] − m = 從 nums[j] 沿數軸往左走 m 這麼遠，落到的位置


要跟 nums[j] 距離不超過 m，左邊那個數就不能比 nums[j] 小太多，最多只能小 m。「小 m」的那個位置就是 nums[j] - m，所以它是一條及格線。
用數線來想。站在 nums[j] 上，手臂長度是 m，往左伸手：
形象圖:
        target = nums[j] - m          nums[j]
              ↓                          ↓
  ────●───────┼──────●────●────●─────────●────
      1       4      4    4    4         6
   搆不到     |←──────── 手臂長 m ───────→|
   (太遠)              搆得到


假設:
nums = [1,4,4,4,6,9], k = 7
列出距離:
0 0 0 2 2 2 | 3 3 3 3 5 5 5 5 8

狀態:
l = 0, r = 8, m = 4
j = 0, nums[j] = 1, target = -3, cnt = 0
j = 1, nums[j] = 4, target = 0, cnt = 1
j = 2, nums[j] = 4, target = 0, cnt = 3
j = 3, nums[j] = 4, target = 0, cnt = 6
j = 4, nums[j] = 6, target = 2, cnt = 9
j = 5, nums[j] = 9, target = 5, cnt = 10 <---補一張形象圖:

                       target = 5      nums[j] = 9
                           ↓                ↓
  ────●──────────●●●───────┼────●───────────●──
      1          4 4 4     5    6           9
     [0]       [1][2][3]       [4]         [5]
     搆不到      搆不到              搆得到

假設答案距離是4, nums中距離 ≤ 4 的數對共10對
cnt = 10 ≥ k = 7, 代表答案 ≤ 4, 但 4 本身可能是答案, 所以要留著
右邊界往左, r = m = 4

l = 0, r = 4, m = 2
j = 0, nums[j] = 1, target = -1, cnt = 0
j = 1, nums[j] = 4, target = 2, cnt = 0
j = 2, nums[j] = 4, target = 2, cnt = 1
j = 3, nums[j] = 4, target = 2, cnt = 3
j = 4, nums[j] = 6, target = 4, cnt = 6
j = 5, nums[j] = 9, target = 7, cnt = 6

假設答案距離是2, nums中距離 ≤ 2 的數對共6對
cnt = 6 < k = 7, 代表答案一定 > 2, 2 可以排除
左邊界往右, l = m + 1 = 3

l = 3, r = 4, m = 3
j = 0, nums[j] = 1, target = -2, cnt = 0
j = 1, nums[j] = 4, target = 1, cnt = 1
j = 2, nums[j] = 4, target = 1, cnt = 3
j = 3, nums[j] = 4, target = 1, cnt = 6
j = 4, nums[j] = 6, target = 3, cnt = 9
j = 5, nums[j] = 9, target = 6, cnt = 10

假設答案距離是3, nums中距離 ≤ 3 的數對共10對
cnt = 10 ≥ k = 7, 代表答案 ≤ 3, 3 本身可能是答案
右邊界往左, r = m = 3

l = 3, r = 3, l == r 迴圈結束, 回傳 r = 3
官方解答:
https://leetcode.cn/problems/find-k-th-smallest-pair-distance/
*/